package com.onlineexam.result;

import com.onlineexam.examination.Exam;
import com.onlineexam.submission.Submission;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Logger;

/**
 * RESULT GENERATION MODULE.
 *  - Evaluates answers ASYNCHRONOUSLY with CompletableFuture.
 *  - A Semaphore allows only 3 AI evaluations at the same time.
 *  - A ReentrantLock protects the shared results list (accurate results, no duplicates).
 */
public class ResultService {

    private static final Logger LOGGER = Logger.getLogger(ResultService.class.getName());
    private static final int MAX_PARALLEL_AI_EVALUATIONS = 3;

    private final AnswerEvaluator answerEvaluator;
    private final ResultCalculator resultCalculator;
    private final ExecutorService evaluationPool;

    // CONCEPT: Semaphore with 3 permits = at most 3 AI evaluations at the same time
    private final Semaphore aiEvaluatorSlots = new Semaphore(MAX_PARALLEL_AI_EVALUATIONS);
    private final List<Result> results = new ArrayList<>();
    private final ReentrantLock resultsLock = new ReentrantLock();   // protects the shared results list
    private final AtomicInteger failedEvaluations = new AtomicInteger(0);   // thread-safe failure counter

    public ResultService(AnswerEvaluator answerEvaluator,
                         ResultCalculator resultCalculator,
                         ExecutorService evaluationPool) {
        this.answerEvaluator = answerEvaluator;
        this.resultCalculator = resultCalculator;
        this.evaluationPool = evaluationPool;
    }

    /**
     * Starts the evaluation and returns IMMEDIATELY with a CompletableFuture.
     * The caller does not wait; the work continues on the evaluation pool threads.
     */
    public CompletableFuture<Result> evaluateAsync(Submission submission, Exam exam) {
        // CONCEPT: CompletableFuture chain -> supplyAsync -> thenApply -> thenApply -> exceptionally
        // Step 1: AI marks the answers on a pool thread
        CompletableFuture<Integer> markingTask = CompletableFuture.supplyAsync(
                () -> evaluateAnswers(submission, exam), evaluationPool);

        // Step 2: turn the score into a Result (percentage + grade)
        CompletableFuture<Result> resultTask = markingTask.thenApply(
                correctAnswers -> createResult(submission, exam, correctAnswers));

        // Step 3: save the result; Step 4: if anything failed, handle it safely
        return resultTask
                .thenApply(this::storeResult)
                .exceptionally(error -> handleFailure(submission, error));
    }

    private int evaluateAnswers(Submission submission, Exam exam) {
        boolean acquired = false;
        try {
            aiEvaluatorSlots.acquire();   // take a permit (waits if all 3 are in use)
            acquired = true;
            LOGGER.log(java.util.logging.Level.INFO, "{0} is evaluating answers of {1} (free AI slots: {2})",
                    new Object[] {Thread.currentThread().getName(), submission.getStudentId(),
                        aiEvaluatorSlots.availablePermits()});
            return answerEvaluator.countCorrectAnswers(submission.getAnswers(), exam.getAnswerKey());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Evaluation interrupted for " + submission.getStudentId(), e);
        } finally {
            if (acquired) {
                aiEvaluatorSlots.release();   // give the permit back (in finally = always)
            }
        }
    }

    private Result createResult(Submission submission, Exam exam, int correctAnswers) {
        double percentage = resultCalculator.calculatePercentage(correctAnswers, exam.getTotalQuestions());
        String grade = resultCalculator.calculateGrade(percentage);
        return new Result(submission.getStudentId(), submission.getExamId(),
                correctAnswers, exam.getTotalQuestions(), percentage, grade);
    }

    private Result storeResult(Result result) {
        // LOCK: one thread at a time checks for an old result and adds the new one
        resultsLock.lock();
        try {
            for (Result saved : results) {
                if (saved.getStudentId().equals(result.getStudentId())
                        && saved.getExamId().equals(result.getExamId())) {
                    // duplicate result -> rejected (accurate results)
                    throw new IllegalStateException("Result already exists for " + result.getStudentId());
                }
            }
            results.add(result);
        } finally {
            resultsLock.unlock();
        }
        LOGGER.info("Result saved for " + result.getStudentId() + ": " + result.getGrade());
        return result;
    }

    private Result handleFailure(Submission submission, Throwable error) {
        failedEvaluations.incrementAndGet();
        LOGGER.warning("Evaluation failed for " + submission.getStudentId() + ": " + error.getMessage());
        return null;   // fail-safe: one failed paper does not stop the whole system
    }

    public List<Result> getResults() {
        resultsLock.lock();
        try {
            return new ArrayList<>(results);
        } finally {
            resultsLock.unlock();
        }
    }

    public int getFailedEvaluations() {
        return failedEvaluations.get();
    }
}
