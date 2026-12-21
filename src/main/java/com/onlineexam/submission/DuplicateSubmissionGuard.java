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

    private final List<String> acceptedSubmissions = new ArrayList<>();
    private final ReentrantLock lock = new ReentrantLock();

    /**
     * @return true the first time this student submits this exam,
     *         false for every later attempt (duplicate).
     */
    public boolean markAsSubmitted(String studentId, String examId) {
        String key = studentId + "-" + examId;
        lock.lock();
        try {
            if (acceptedSubmissions.contains(key)) {
                return false;
            }
            acceptedSubmissions.add(key);
            return true;
        } finally {
            lock.unlock();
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
