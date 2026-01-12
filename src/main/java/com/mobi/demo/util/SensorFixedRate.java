package com.mobi.demo.util;

import com.mobi.demo.runnables.ApiTask;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SensorFixedRate {
    public static void main(String[] args) {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

        System.out.println("Start recording sensor data ....");

        scheduler.scheduleWithFixedDelay(new ApiTask(),0,10, TimeUnit.SECONDS);
        try
        {
            Thread.sleep(60000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        scheduler.shutdown();

    }
}
