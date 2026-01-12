package com.mobi.demo.util;

import com.mobi.demo.runnables.TaskDemo;
import com.mobi.demo.runnables.TicketTask;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TicketBookingExecutor {
    public static void main(String[] args) {
        System.out.println("Number of core: " + Runtime.getRuntime().availableProcessors());
        ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
       TicketBooking booking = new TicketBooking();
        for (int i = 0; i < 15; i++) {
            executor.execute(new TicketTask(booking));
        }
        executor.shutdown();
    }
}
