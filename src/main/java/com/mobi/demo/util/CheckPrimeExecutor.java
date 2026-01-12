package com.mobi.demo.util;

import com.mobi.demo.runnables.PrimeTask;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

public class CheckPrimeExecutor {
    public static void main(String[] args) {
        int from = 1;
        int to = 1000;
        int part = 4;

        int total =  to - from + 1;
        int chunks = total / part;

        List<Callable<List<Integer>>> tasks = new ArrayList<Callable<List<Integer>>>();
        int start = from;
        for (int i = 0; i < part; i++) {
            int end = (i == part - 1) ? to : start + chunks - 1;
            tasks.add(new PrimeTask(start,end));
            start = end + 1;
        }

        ExecutorService pool = Executors.newFixedThreadPool(part);
        try
        {
            List<Future<List<Integer>>> futures = pool.invokeAll(tasks);
            int sumPrimes = 0;
            List<Integer> primes = new ArrayList<>();
            for (Future<List<Integer>> future : futures) {
                primes.addAll(future.get());
                sumPrimes+= future.get().stream().mapToInt(Integer::intValue).sum();
            }
            Collections.sort(primes);
            System.out.println(String.format("Number of primes: %d", primes.size()));
            System.out.println(primes);
            System.out.println("Sum of primes: " + sumPrimes);
        }
        catch (InterruptedException | ExecutionException e)
        {
            e.printStackTrace();
        }
        finally {
            pool.shutdown();
        }
    }
}
