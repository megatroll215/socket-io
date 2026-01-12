package com.mobi.demo.runnables;

import java.util.Random;

public class ApiTask implements Runnable {
    static Random rand = new Random();
    @Override
    public void run() {
        System.out.println("Đang gọi API: ..." + System.currentTimeMillis());

        var apiResponseTime = 2 * rand.nextInt(4);

        try {
            Thread.sleep(apiResponseTime*1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        System.out.println("Dữ liệu nhận được sau: " + apiResponseTime+ " giây.");

    }
}
