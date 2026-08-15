package mypackage;

import java.util.concurrent.TimeUnit;

public class Odd implements Runnable {
    private final int times;
    private final Counter counter;
    public Odd(Counter counter, int times) {
        this.times = times;
        this.counter = counter;
    }
    @Override
    public void run() {
        long startTime = System.nanoTime();
        for (int i = 0; i < times; i++) {
            while (!counter.getOdd()) {
                Thread.onSpinWait();
            }
            System.out.println("Odd - " + counter.doCount());
        }
        long endTime = System.nanoTime();
        long elapsedNanos = endTime - startTime;
        long elapsedMicros = TimeUnit.NANOSECONDS.toMicros(elapsedNanos);
        System.out.println("Odd elapsed: " + elapsedMicros);
    }
}
