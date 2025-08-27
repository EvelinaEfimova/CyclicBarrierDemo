package org.example;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ThreadLocalRandom;

public class ComplexTask implements Runnable {
    private final int taskId;
    private final int[] results;
    private final CyclicBarrier barrier;

    public ComplexTask(int taskId, int[] results, CyclicBarrier barrier) {
        this.taskId = taskId;
        this.results = results;
        this.barrier = barrier;
    }

    public void execute() {
        int work = ThreadLocalRandom.current().nextInt(10, 51);
        try {
            Thread.sleep(work * 10L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        results[taskId] = work;
        System.out.printf("Task-%d done with result=%d (thread=%s)%n",
                taskId, work, Thread.currentThread().getName());
    }

    @Override
    public void run() {
        execute();
        try {
            barrier.await();
        } catch (InterruptedException | BrokenBarrierException e) {
            Thread.currentThread().interrupt();
        }
    }
}
