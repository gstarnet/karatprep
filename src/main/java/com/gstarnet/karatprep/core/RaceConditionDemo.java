package com.gstarnet.karatprep.core;

import java.util.concurrent.atomic.AtomicInteger;

public class RaceConditionDemo {

    public static void main(String[] args) throws InterruptedException {
        Counter unsafeCounter = new Counter();
        AtomicInteger safeCounter = new AtomicInteger();

        Thread first = new Thread(() -> incrementMany(unsafeCounter, safeCounter));
        Thread second = new Thread(() -> incrementMany(unsafeCounter, safeCounter));
        first.start();
        second.start();
        first.join();
        second.join();

        System.out.println("Unsafe count may be below 200000: " + unsafeCounter.value);
        System.out.println("Safe count: " + safeCounter.get());
    }

    private static void incrementMany(Counter unsafeCounter, AtomicInteger safeCounter) {
        for (int i = 0; i < 100_000; i++) {
            unsafeCounter.value++;
            safeCounter.incrementAndGet();
        }
    }

    private static final class Counter {
        private int value;
    }
}
