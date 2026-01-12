package com.mobi.demo.util;

import com.mobi.demo.runnables.TaskDemo;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SingleThreadExecutor {
    public static void main(String[] args) {
        System.out.println("Number of core: " + Runtime.getRuntime().availableProcessors());
        ExecutorService executor = Executors.newWorkStealingPool(Runtime.getRuntime().availableProcessors());
        for (int i = 0; i < 6; i++) {
            executor.execute(new TaskDemo("Thread-"+ i));
        }
        executor.shutdown();
    }
}

