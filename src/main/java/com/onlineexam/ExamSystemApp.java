package com.onlineexam;

import com.onlineexam.common.NamedThreadFactory;
import com.onlineexam.result.AiAnswerEvaluator;
import com.onlineexam.result.Result;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * DEMO: many students submit their answers at the same time.
 * Includes one duplicate, one late and one unregistered submission.
 */
public class ExamSystemApp {

    private static final String EXAM_ID = "SE423-FINAL";

    public static void main(String[] args) throws InterruptedException {
        // One clean line per log message: [time] [thread] message
        System.setProperty("java.util.logging.SimpleFormatter.format", "[%1$tT] %5$s%n");

        OnlineExamSystem system = new OnlineExamSystem(new AiAnswerEvaluator(300), 5, 3);

        LocalDateTime deadline = LocalDateTime.now().plusHours(1);
        system.createExam(EXAM_ID, "Software Construction Final",
                answers("B", "Thread Pool", "Semaphore", "TRUE", "CompletableFuture"), deadline);

        for (int i = 1; i <= 8; i++) {
            system.registerStudent("S0" + i, "Student " + i);
        }
        system.start();

        // PRODUCERS: 4 threads submit for students at the same time
        ExecutorService studentPool = Executors.newFixedThreadPool(4, new NamedThreadFactory("student"));
        LocalDateTime onTime = deadline.minusMinutes(10);
        submitInBackground(studentPool, system, "S01", answers("B", "Thread Pool", "Semaphore", "TRUE", "CompletableFuture"), onTime);
        submitInBackground(studentPool, system, "S02", answers("b", " thread  pool ", "Semaphore", "true", "Future"), onTime);
        submitInBackground(studentPool, system, "S03", answers("A", "Thread Pool", "Lock", "TRUE", "CompletableFuture"), onTime);
        // DUPLICATE: S03 submits a second time
        submitInBackground(studentPool, system, "S03", answers("B", "Thread Pool", "Semaphore", "TRUE", "CompletableFuture"), onTime);
        submitInBackground(studentPool, system, "S04", answers("C", "Thread", "Lock", "FALSE", "Future"), onTime);
        submitInBackground(studentPool, system, "S05", answers("B", "Thread Pool", "Semaphore", "FALSE", "Future"), onTime);
        submitInBackground(studentPool, system, "S06", answers("B", "Thread Pool", "Mutex", "TRUE", "CompletableFuture"), onTime);
        submitInBackground(studentPool, system, "S07", answers("B", "Pool", "Semaphore", "TRUE", "Callable"), onTime);
        submitInBackground(studentPool, system, "S08", answers("B", "Thread Pool", "Semaphore", "TRUE", "CompletableFuture"), deadline.plusMinutes(5));   // LATE: after the deadline
        // UNKNOWN: S99 is not registered
        submitInBackground(studentPool, system, "S99", answers("B", "Thread Pool", "Semaphore", "TRUE", "CompletableFuture"), onTime);

        studentPool.shutdown();
        studentPool.awaitTermination(30, TimeUnit.SECONDS);
        system.shutdown();

        printResults(system);
    }

    private static void submitInBackground(ExecutorService pool, OnlineExamSystem system,
                                           String studentId, List<String> answers, LocalDateTime time) {
        pool.execute(() -> {
            try {
                System.out.println("[" + Thread.currentThread().getName() + "] " + studentId + " submits answers");
                system.submitAnswers(studentId, EXAM_ID, answers, time);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    private static List<String> answers(String... values) {
        List<String> list = new ArrayList<>();
        for (String value : values) {
            list.add(value);
        }
        return list;
    }

    private static void printResults(OnlineExamSystem system) {
        System.out.println();
        System.out.println("================ RESULTS ================");
        System.out.println("Student | Correct | Percentage | Grade");
        for (Result result : system.getResults()) {
            System.out.printf("%-7s | %3d / %d | %8.1f%% | %s%n", result.getStudentId(),
                    result.getCorrectAnswers(), result.getTotalQuestions(),
                    result.getPercentage(), result.getGrade());
        }
        System.out.println("-----------------------------------------");
        System.out.println("Accepted submissions : " + system.getAcceptedCount());
        System.out.println("Rejected submissions : " + system.getRejectedCount());
        System.out.println("Results generated    : " + system.getResults().size());
    }
}
