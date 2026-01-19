package com.mobi.demo.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;

public class SequencedCollection{
    public static void main(String[] args) {
        java.util.SequencedCollection<String> sequencedCollection = new ArrayList<>();
        sequencedCollection.add("A");
        sequencedCollection.add("B");
        sequencedCollection.add("C");
        sequencedCollection.add("D");
        sequencedCollection.add("E");
        sequencedCollection.add("F");
        sequencedCollection.add("G");
        sequencedCollection.add("H");
        sequencedCollection.add("I");
        sequencedCollection.add("K");
        System.out.println(sequencedCollection.getFirst());
        sequencedCollection.removeFirst();
        System.out.println(sequencedCollection.getLast());
        sequencedCollection.removeLast();
        System.out.println(sequencedCollection.size());
        System.out.println("reversed : " + sequencedCollection.reversed() );
    }
}
