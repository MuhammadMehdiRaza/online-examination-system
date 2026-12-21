package com.onlineexam;

import com.onlineexam.common.NamedThreadFactory;
import com.onlineexam.examination.Exam;
import com.onlineexam.examination.ExamService;
import com.onlineexam.result.AnswerEvaluator;
import com.onlineexam.result.Result;
import com.onlineexam.result.ResultCalculator;
import com.onlineexam.result.ResultService;
import com.onlineexam.student.Student;
import com.onlineexam.student.StudentService;
import com.onlineexam.submission.DuplicateSubmissionGuard;
import com.onlineexam.submission.Submission;
import com.onlineexam.submission.SubmissionProcessor;
import com.onlineexam.submission.SubmissionQueue;
import com.onlineexam.submission.SubmissionValidator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * FACADE: connects the four modules (student, examination, submission, result)
 * and gives the outside world a few simple methods.
 */
// CONCEPT: Facade + low coupling -> the ONLY place where the modules are created and joined
public class OnlineExamSystem {

    private static final int AI_EVALUATION_THREADS = 3;

    private final StudentService studentService = new StudentService();
    private final ExamService examService = new ExamService();
    private final SubmissionQueue submissionQueue;
    private final ResultService resultService;
    private final SubmissionProcessor submissionProcessor;
    private final ExecutorService evaluationPool;

    public OnlineExamSystem(AnswerEvaluator answerEvaluator, int queueCapacity, int consumerCount) {
        this.submissionQueue = new SubmissionQueue(queueCapacity);
        // THREAD POOL for asynchronous AI evaluation (ai-evaluator-1..3)
        this.evaluationPool = Executors.newFixedThreadPool(AI_EVALUATION_THREADS,
                new NamedThreadFactory("ai-evaluator"));
        this.resultService = new ResultService(answerEvaluator, new ResultCalculator(), evaluationPool);
        SubmissionValidator validator = new SubmissionValidator(studentService, examService,
                new DuplicateSubmissionGuard());
        this.submissionProcessor = new SubmissionProcessor(submissionQueue, validator,
                examService, resultService, consumerCount);
    }

    public void registerStudent(String studentId, String name) {
        studentService.registerStudent(new Student(studentId, name));
    }

    public void createExam(String examId, String title, List<String> answerKey, LocalDateTime deadline) {
        examService.createExam(new Exam(examId, title, answerKey, deadline));
    }

    public void start() {
        submissionProcessor.startConsumers();
    }

    /** PRODUCER: a student puts a submission into the shared queue. */
    public void submitAnswers(String studentId, String examId, List<String> answers,
                              LocalDateTime submittedAt) throws InterruptedException {
        submissionQueue.put(new Submission(studentId, examId, answers, submittedAt));   // PRODUCER: put into the shared BlockingQueue
    }

    /** Stops consumers, waits for every async evaluation, then closes the AI pool. */
    public void shutdown() throws InterruptedException {
        submissionProcessor.stopConsumers();
        submissionProcessor.waitForAllResults();
        evaluationPool.shutdown();
        if (!evaluationPool.awaitTermination(30, TimeUnit.SECONDS)) {
            evaluationPool.shutdownNow();
        }
    }

    public List<Result> getResults() {
        return resultService.getResults();
    }

    public int getAcceptedCount() {
        return submissionProcessor.getAcceptedCount();
    }

    public int getRejectedCount() {
        return submissionProcessor.getRejectedCount();
    }
}
