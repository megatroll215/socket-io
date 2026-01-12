package com.mobi.demo.util;

import com.mobi.demo.runnables.NumberPrinterTask;
import com.mobi.demo.util.constant.NumberType;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NumberPrinterExecutor {
    public static void main(String[] args) {
        ExecutorService executorService = Executors.newFixedThreadPool(2);
        NumberPrinterTask numberPrinterTask = new NumberPrinterTask(1,10);
        executorService.execute(()->numberPrinterTask.print(NumberType.ODD));
        executorService.execute(()->numberPrinterTask.print(NumberType.EVEN));
        executorService.shutdown();
    }
}
