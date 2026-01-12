package com.mobi.demo.runnables;

import com.mobi.demo.util.TicketBooking;

public class TicketTask implements Runnable {

    private TicketBooking system;

    public TicketTask(TicketBooking system)
    {
        this.system = system;
    }

    @Override
    public void run() {
        system.bookSeat("Customer " + Thread.currentThread().getName());
    }
}
