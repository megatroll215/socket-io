package com.mobi.demo.runnables;

public class TaskDemo implements Runnable 
{

    private String threadName;

    public TaskDemo(String threadName) {
        this.threadName = threadName;
    }

    @Override
    public void run() {
        System.out.println("Thread : " + threadName+ "State: Running .... " + "Time: " + System.currentTimeMillis()/1000 + "s");
        try
        {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        System.out.println("Thread : " + threadName+ "State: Finished .... " + "Time: " + System.currentTimeMillis()/1000 + "s");
    }
}
