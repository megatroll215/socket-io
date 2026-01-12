package com.mobi.demo.runnables;

import com.mobi.demo.util.NumberUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

public class PrimeTask implements Callable<List<Integer>> {

    private int start;
    private int end;

    public PrimeTask(int start, int end) {
        this.start = start;
        this.end = end;
    }
    @Override
    public List<Integer> call() throws Exception {
        //check prime
        List<Integer> primes = new ArrayList<Integer>();
        for (int i = start; i <= end; i++) {
            if (NumberUtil.isPrime(i)
            ) {
                primes.add(i);
            }
        }
        return primes;
    }
}
