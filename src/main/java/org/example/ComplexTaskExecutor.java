package org.example;

import java.util.Arrays;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ComplexTaskExecutor {
    private final int poolSize;

    public ComplexTaskExecutor(int poolSize) {
        if (poolSize <= 0) throw new IllegalArgumentException("poolSize must be > 0");
        this.poolSize = poolSize;
    }

    public void executeTasks(int numberOfTasks) {
        if (numberOfTasks <= 0) throw new IllegalArgumentException("numberOfTasks must be > 0");

        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        int[] results = new int[numberOfTasks];

        CyclicBarrier barrier = new CyclicBarrier(numberOfTasks, () -> {
            int sum = Arrays.stream(results).sum();
            System.out.printf("All %d tasks reached barrier. Combined result = %d%n",
                    numberOfTasks, sum);
        });

        for (int i = 0; i < numberOfTasks; i++) {
            executor.submit(new ComplexTask(i, results, barrier));
        }

        executor.shutdown();
        try {
            if (!executor.awaitTermination(1, TimeUnit.MINUTES)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
