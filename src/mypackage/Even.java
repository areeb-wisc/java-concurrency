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
            counter.doLock();
            while (counter.getNum().get() % 2 == 1) {
                try {
                    counter.getIsEven().await();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            System.out.println("Even - " + counter.getNum().getAndIncrement());
            counter.getIsOdd().signal();
            counter.doUnlock();
        }
        long endTime = System.nanoTime();
        long elapsedNanos = endTime - startTime;
        long elapsedMicros = TimeUnit.NANOSECONDS.toMicros(elapsedNanos);
        System.out.println("Even elapsed: " + elapsedMicros);

    }
}
