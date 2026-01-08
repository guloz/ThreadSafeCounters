package org.example.exercises;

import java.util.concurrent.atomic.AtomicInteger;

public class MultiThreadSafeExercise {

    // Thread-safe shared counter
    private AtomicInteger threadSafeCounter = new AtomicInteger(0);

    public static void main(String[] args) {

        MultiThreadSafeExercise exercise = new MultiThreadSafeExercise();

        double[] newOrders = {0.10, 0.20, 0.05};

        // Single-threaded counting
        int normalCount = exercise.countOrdersForEach(newOrders);
        System.out.println("Normal count: " + normalCount);

        // Thread-safe counting
        exercise.countOrdersThreadSafe(newOrders);
        System.out.println("Thread-safe count: " + exercise.getCount());
    }

    //  NOT thread-safe (OK for single thread)
    public int countOrdersForEach(double[] prices) {

        int counter = 0;

        for (double price : prices) {
            if (price < 0.15) {
                counter++;
            }
        }
        return counter;
    }

    // Thread-safe (safe with multiple threads)
    public void countOrdersThreadSafe(double[] prices) {

        for (double price : prices) {
            if (price < 0.15) {
                threadSafeCounter.incrementAndGet();
            }
        }
    }

    public int getCount() {
        return threadSafeCounter.get();
    }
}
