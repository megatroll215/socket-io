package com.mobi.demo.runnables;

import com.mobi.demo.util.constant.NumberType;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NumberPrinterTask  {
    private int startIndex;
    private int endIndex;

    public NumberPrinterTask(int startIndex, int endIndex)
    {
        this.startIndex = startIndex;
        this.endIndex = endIndex;

    }

    private boolean isMyTurn(NumberType type, int n) {
        return (type == NumberType.ODD) ? (n % 2 == 1) : (n % 2 == 0);
    }


    public synchronized void print(NumberType numberType)
    {
        while (true)
        {
            try
            {
                while (startIndex <= endIndex && !isMyTurn(numberType, startIndex))
                {
                    try
                    {
                        wait();
                    }
                    catch (InterruptedException e)
                    {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                if (startIndex  > endIndex)
                {
                    notifyAll();
                    return;
                }
                System.out.println(numberType.toString()+ " : "+  startIndex);
                startIndex++;
                notifyAll();
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        ExecutorService executorService = Executors.newFixedThreadPool(2);
        NumberPrinterTask numberPrinterTask = new NumberPrinterTask(1,10);
        executorService.execute(()->numberPrinterTask.print(NumberType.ODD));
        executorService.execute(()->numberPrinterTask.print(NumberType.EVEN));
        executorService.shutdown();
    }
}

