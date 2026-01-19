package com.mobi.demo.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Executors;

public class VirtualThreadTiming {
    public static void main(String[] args) throws Exception {
        int tasks = 1000;

        long start = System.nanoTime();

        ExecutorService executor =
                Executors.newVirtualThreadPerTaskExecutor();

        for (int i = 0; i < tasks; i++) {
            executor.submit(() -> {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.MINUTES);

        long end = System.nanoTime();

        System.out.println("Virtual Thread time: " +
                (end - start) / 1_000_000 + " ms");
    }
}
