package com.mobi.demo.util;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class TicketBooking {
    private AtomicInteger availableSeats= new AtomicInteger(10);
    private List<String> bookedSeat = new ArrayList<>();
    ReentrantLock lock = new ReentrantLock();
    public  void bookSeat(String customer)
    {


            System.out.println(customer + " is booking a seat ... ");
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            lock.lock();
        try {
            try {
                if (availableSeats.get() > 0) {
                    availableSeats.getAndDecrement();
                    bookedSeat.add(customer);
                    System.out.println(customer + " booked seat ! available seat remains:  " + availableSeats);
                } else {
                    System.out.println(customer + " cannot book seat, out of number!");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } finally {
            lock.unlock();
        }

    }
}
