package mypackage;

import java.util.concurrent.TimeUnit;

public class Even implements Runnable {
    private final int times;
    private final Counter counter;
    public Even(Counter counter, int times) {
        this.counter = counter;
        this.times = times;
    }

    @Override
    public void run() {
        long startTime = System.nanoTime();
        for (int i = 0; i < times; i++) {
            while (counter.getOdd()) {
                Thread.onSpinWait();
            }
            System.out.println("Even - " + counter.doCount());
        }
        long endTime = System.nanoTime();
        long elapsedNanos = endTime - startTime;
        long elapsedMicros = TimeUnit.NANOSECONDS.toMicros(elapsedNanos);
        System.out.println("Even elapsed: " + elapsedMicros);

    }
}
