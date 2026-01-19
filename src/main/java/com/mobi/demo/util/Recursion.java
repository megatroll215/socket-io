package com.mobi.demo.util;

public class Recursion {
    public static void main(String[] args) {
        recursion(1,10);
        System.out.println();
        System.out.println(fibonacci(5));
    }
    public static void recursion(int n, int max) {
        if (n >= max) {return;}
        System.out.print(n+ "\t");
        recursion(n + 1, max);
    }

    public static int fibonacci(int n)
    {
        if(n==0 || n==1) return n;
        return fibonacci(n-1) + fibonacci(n-2);
    }
}
