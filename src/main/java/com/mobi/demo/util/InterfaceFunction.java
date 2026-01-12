package com.mobi.demo.util;

import java.util.function.*;

public class InterfaceFunction {
    public static void main(String[] args) {
        Predicate<Integer> checkNumber = (n) -> n%2==0;
        Consumer<Integer> checkNumber1 = (n) -> System.out.println(n);
        checkNumber1.accept(2);
        Supplier<Double> checkNumber2 = () -> Math.random();
        System.out.println(checkNumber2.get());
        BiFunction<Integer, Integer, Integer> checkNumber3 = (a,b) -> Math.subtractExact(a,b);
        System.out.println(checkNumber3.apply(3,4));
    }
}
