package com.mobi.demo.util;

import java.util.Random;

public class NewSwitchCase {
    public static void main(String[] args) {
        int number = new Random().nextInt(1,10);
        switch (number)
        {
            case 1,3,5,7 ->
                    {
                        System.out.println("Number: " + number);
                        System.out.println(Math.sqrt(number));
                    }
            case 2,4,6,8 ->
                    {
                        System.out.println("Number: " + number);
                        System.out.println(Math.exp(number));
                    }

            default -> System.out.println("Error");
        }
        Object o = """
                My name is Tuan.
                Im from Vietnam,
                Nice to meet you!! ^^
                """;
        if(o instanceof String out)
        {
            System.out.println("String: " + o);
        }
        else if(o instanceof Number out)
        {
            System.out.println(Math.sqrt(out.doubleValue()));
        }
        else
        {
            System.out.println("Error");
        }
    }
}
