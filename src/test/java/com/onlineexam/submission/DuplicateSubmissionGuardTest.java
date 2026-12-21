package com.onlineexam.submission;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks that the ReentrantLock really stops duplicates, even under concurrency. */
class DuplicateSubmissionGuardTest {

    @Test
    void firstSubmissionIsAcceptedSecondIsRejected() {
        DuplicateSubmissionGuard guard = new DuplicateSubmissionGuard();
        assertTrue(guard.markAsSubmitted("S01", "E1"));
        assertFalse(guard.markAsSubmitted("S01", "E1"));
    }

    @Test
    void sameStudentCanSubmitDifferentExams() {
        DuplicateSubmissionGuard guard = new DuplicateSubmissionGuard();
        assertTrue(guard.markAsSubmitted("S01", "E1"));
        assertTrue(guard.markAsSubmitted("S01", "E2"));
    }

    @Test
    void onlyOneOfFiftySimultaneousDuplicatesIsAccepted() throws Exception {
        DuplicateSubmissionGuard guard = new DuplicateSubmissionGuard();
        ExecutorService pool = Executors.newFixedThreadPool(10);
        List<Future<Boolean>> futures = new ArrayList<>();

        for (int i = 0; i < 50; i++) {
            futures.add(pool.submit(() -> guard.markAsSubmitted("S01", "E1")));
        }

        int acceptedCount = 0;
        for (Future<Boolean> future : futures) {
            if (future.get()) {
                acceptedCount++;
            }
        }
        pool.shutdown();

        assertEquals(1, acceptedCount);
        assertEquals(1, guard.getAcceptedCount());
    }
}
