package mypackage;

import utils.TickTock;

public class Odd implements Runnable {
    private final int times;
    private final Counter counter;
    public Odd(Counter counter, int times) {
        this.times = times;
        this.counter = counter;
    }
    @Override
    public void run() {
        try (TickTock _ = new TickTock("Odd")) {
            for (int i = 0; i < times; i++) {
                counter.doLock();
                while (counter.getNum().get() % 2 == 0) {
                    try {
                        counter.getIsOdd().await();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
                System.out.println("Odd - " + counter.getNum().getAndIncrement());
                counter.getIsEven().signal();
                counter.doUnlock();
            }
        }
    }
}