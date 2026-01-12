package com.mobi.demo.runnables;

import java.util.Random;

public class SensorTask implements Runnable {
    static Random rand = new Random();

    @Override
    public void run() {
        double temperature = 20 + rand.nextDouble()*10;
        System.out.println("Cập nhật dữ liệu cảm biến: " + temperature + " degree C " + System.currentTimeMillis());
    }
}
