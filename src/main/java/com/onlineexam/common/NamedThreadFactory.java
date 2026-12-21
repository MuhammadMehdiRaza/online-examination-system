package com.onlineexam.common;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Gives pool threads readable names such as "consumer-1" or "ai-evaluator-2",
 * so the console output clearly shows which thread did which job.
 */
// readable thread names make the concurrent output easy to follow
public class NamedThreadFactory implements ThreadFactory {

    private final String prefix;
    private final AtomicInteger counter = new AtomicInteger(0);

    public NamedThreadFactory(String prefix) {
        this.prefix = prefix;
    }

    @Override
    public Thread newThread(Runnable task) {
        return new Thread(task, prefix + "-" + counter.incrementAndGet());
    }
}
