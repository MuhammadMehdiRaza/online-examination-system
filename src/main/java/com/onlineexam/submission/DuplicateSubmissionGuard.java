package com.onlineexam.submission;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Prevents DUPLICATE submissions using an explicit lock (ReentrantLock).
 *
 * Without the lock, two threads could both "check" at the same time, both see
 * that the student has not submitted yet, and both "add" -> duplicate (race condition).
 * With the lock, the check and the add happen as ONE step by ONE thread at a time.
 */
public class DuplicateSubmissionGuard {

    // SHARED DATA: every consumer thread reads and writes this list
    private final List<String> acceptedSubmissions = new ArrayList<>();
    // CONCEPT: ReentrantLock (explicit lock) protects the shared list
    private final ReentrantLock lock = new ReentrantLock();

    /**
     * @return true the first time this student submits this exam,
     *         false for every later attempt (duplicate).
     */
    public boolean markAsSubmitted(String studentId, String examId) {
        String key = studentId + "-" + examId;
        // LOCK: from here only ONE thread can run the check + add (critical section)
        lock.lock();
        try {
            // CHECK: already submitted? -> duplicate, reject
            if (acceptedSubmissions.contains(key)) {
                return false;
            }
            acceptedSubmissions.add(key);   // ACT: remember this student + exam
            return true;
        } finally {
            lock.unlock();   // UNLOCK in finally: always runs, even after an exception (no stuck lock)
        }
    }

    public int getAcceptedCount() {
        lock.lock();
        try {
            return acceptedSubmissions.size();
        } finally {
            lock.unlock();
        }
    }
}
