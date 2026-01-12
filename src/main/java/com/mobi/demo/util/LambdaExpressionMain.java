package com.mobi.demo.util;

import com.mobi.demo.service.Calculator;

public class LambdaExpressionMain {


    public static void main(String[] args) {

        Calculator s = (a,b)-> a+b;
        Cal mul = (a,b)-> a*b;
        System.out.println(s.calculate(4,6));
        System.out.println(mul.cal(4,6));
    }

    interface Cal {
        int cal(int a, int b);
    }
}
