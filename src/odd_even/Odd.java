package odd_even;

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
                counter.acquire();
                try {
                    while (!counter.isOdd()) {
                        counter.addToOddWaitlist();
                    }
                    System.out.println("Odd - " + counter.getAndIncrement());
                    counter.signalEvenWaitlist();
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                } finally {
                    counter.release();
                }
            }
        }
    }
}