package com.onlineexam.submission;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * The shared buffer of the PRODUCER-CONSUMER architecture.
 * Producers (students) call put(), consumers (processor workers) call take().
 * BlockingQueue does all the waiting and locking for us:
 *   put()  waits when the queue is full,
 *   take() waits when the queue is empty.
 */
public class SubmissionQueue {

    // CONCEPT: BlockingQueue = thread-safe shared buffer between producers and consumers
    private final BlockingQueue<Submission> queue;

    public SubmissionQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Queue capacity must be greater than zero.");
        }
        this.queue = new LinkedBlockingQueue<>(capacity);   // bounded queue: at most 'capacity' waiting submissions
    }

    /** PRODUCER side. */
    public void put(Submission submission) throws InterruptedException {
        queue.put(submission);   // PRODUCER: waits if the queue is FULL
    }

    /** CONSUMER side. */
    public Submission take() throws InterruptedException {
        return queue.take();   // CONSUMER: waits if the queue is EMPTY
    }

    public int size() {
        return queue.size();
    }
}
