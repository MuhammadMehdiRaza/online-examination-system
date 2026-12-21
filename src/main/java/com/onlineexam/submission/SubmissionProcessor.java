package com.onlineexam.submission;

import com.onlineexam.common.NamedThreadFactory;
import com.onlineexam.examination.Exam;
import com.onlineexam.examination.ExamService;
import com.onlineexam.result.Result;
import com.onlineexam.result.ResultService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

/**
 * SUBMISSION PROCESSING MODULE - the CONSUMER side.
 * A fixed thread pool (ExecutorService) runs several consumer workers.
 * Each worker takes submissions from the queue, validates them,
 * and sends accepted ones for asynchronous evaluation.
 */
public class SubmissionProcessor {

    private static final Logger LOGGER = Logger.getLogger(SubmissionProcessor.class.getName());

    private final SubmissionQueue queue;
    private final SubmissionValidator validator;
    private final ExamService examService;
    private final ResultService resultService;
    private final int consumerCount;
    private final ExecutorService consumerPool;   // CONCEPT: thread pool of consumer workers

    // CONCEPT: AtomicInteger = thread-safe counter (no lost updates when threads add at once)
    private final AtomicInteger acceptedCount = new AtomicInteger(0);
    private final AtomicInteger rejectedCount = new AtomicInteger(0);
    private final List<CompletableFuture<Result>> pendingResults = new ArrayList<>();

    public SubmissionProcessor(SubmissionQueue queue, SubmissionValidator validator,
                               ExamService examService, ResultService resultService,
                               int consumerCount) {
        if (consumerCount <= 0) {
            throw new IllegalArgumentException("At least one consumer is required.");
        }
        this.queue = queue;
        this.validator = validator;
        this.examService = examService;
        this.resultService = resultService;
        this.consumerCount = consumerCount;
        // THREAD POOL (ExecutorService): fixed number of reusable threads named consumer-1, consumer-2 ...
        this.consumerPool = Executors.newFixedThreadPool(consumerCount, new NamedThreadFactory("consumer"));
    }

    /** Starts the consumer workers in the thread pool. */
    public void startConsumers() {
        for (int i = 0; i < consumerCount; i++) {
            consumerPool.execute(this::consumeSubmissions);   // each pool thread runs the consumer loop
        }
    }

    /** Each consumer keeps taking submissions until it receives the poison pill. */
    private void consumeSubmissions() {
        try {
            while (true) {
                Submission submission = queue.take();   // CONSUMER: take next submission (waits if queue is empty)
                // POISON PILL received -> this worker stops
                if (submission.isPoisonPill()) {
                    break;
                }
                handleSubmission(submission);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();   // keep the interrupt flag, do not swallow it
        }
    }

    private void handleSubmission(Submission submission) {
        // validate: unknown student / unknown exam / late / duplicate
        SubmissionStatus status = validator.validate(submission);
        if (status != SubmissionStatus.ACCEPTED) {
            rejectedCount.incrementAndGet();
            LOGGER.log(java.util.logging.Level.WARNING, "{0} rejected {1} -> {2}",
                    new Object[] {Thread.currentThread().getName(), submission.getStudentId(), status});
            return;
        }
        acceptedCount.incrementAndGet();
        LOGGER.info(Thread.currentThread().getName() + " accepted " + submission.getStudentId());
        Exam exam = examService.findExam(submission.getExamId());
        // ASYNC: start AI evaluation and continue at once (this thread does not wait)
        CompletableFuture<Result> future = resultService.evaluateAsync(submission, exam);
        // synchronized block: the futures list is shared by all consumer threads
        synchronized (pendingResults) {
            pendingResults.add(future);
        }
    }

    /** Sends one poison pill per consumer, then waits for the pool to finish. */
    public void stopConsumers() throws InterruptedException {
        for (int i = 0; i < consumerCount; i++) {
            queue.put(Submission.POISON_PILL);   // one stop message per consumer
        }
        consumerPool.shutdown();   // no new tasks; running tasks finish
        if (!consumerPool.awaitTermination(30, TimeUnit.SECONDS)) {
            consumerPool.shutdownNow();
        }
    }

    /** Blocks until every asynchronous evaluation has finished. */
    public void waitForAllResults() {
        List<CompletableFuture<Result>> copy;
        synchronized (pendingResults) {
            copy = new ArrayList<>(pendingResults);
        }
        for (CompletableFuture<Result> future : copy) {
            future.join();   // wait until this async result is finished
        }
    }

    public int getAcceptedCount() {
        return acceptedCount.get();
    }

    public int getRejectedCount() {
        return rejectedCount.get();
    }
}
