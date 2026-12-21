package com.onlineexam;

import com.onlineexam.result.AiAnswerEvaluator;
import com.onlineexam.result.Result;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Integration test: all modules working together with many concurrent students. */
class OnlineExamSystemIntegrationTest {

    // INTEGRATION + CONCURRENCY: 20 students + 5 duplicates submit at once -> 20 accepted, 5 rejected, 20 results
    @Test
    void shouldProcessManyConcurrentSubmissionsWithoutDuplicates() throws Exception {
        OnlineExamSystem system = new OnlineExamSystem(new AiAnswerEvaluator(10), 5, 3);
        LocalDateTime deadline = LocalDateTime.now().plusHours(1);
        List<String> key = new ArrayList<>();
        key.add("A");
        key.add("B");
        system.createExam("E1", "Final", key, deadline);
        for (int i = 1; i <= 20; i++) {
            system.registerStudent("S" + i, "Student " + i);
        }
        system.start();

        // 20 students submit once + students S1..S5 try to submit a second time = 25 submissions
        ExecutorService students = Executors.newFixedThreadPool(8);
        for (int i = 1; i <= 25; i++) {
            final String studentId = (i <= 20) ? "S" + i : "S" + (i - 20);
            students.execute(() -> {
                try {
                    system.submitAnswers(studentId, "E1", key, deadline.minusMinutes(1));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        students.shutdown();
        assertTrue(students.awaitTermination(30, TimeUnit.SECONDS));
        system.shutdown();

        assertEquals(20, system.getAcceptedCount());
        assertEquals(5, system.getRejectedCount());
        assertEquals(20, system.getResults().size());
        for (Result result : system.getResults()) {
            assertEquals("A", result.getGrade());
        }
    }
}
