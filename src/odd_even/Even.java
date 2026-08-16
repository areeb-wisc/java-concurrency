package odd_even;

import utils.TickTock;

public class Even implements Runnable {
    private final int times;
    private final Counter counter;
    public Even(Counter counter, int times) {
        this.counter = counter;
        this.times = times;
    }
    @Override
    public void run() {
        try (TickTock _ = new TickTock("Even")) {
            for (int i = 0; i < times; i++) {
                counter.acquire();
                try {
                    while (counter.isOdd()) {
                        counter.addToEvenWaitlist();
                    }
                    System.out.println("Even - " + counter.getAndIncrement());
                    counter.signalOddWaitlist();
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                } finally {
                    counter.release();
                }
            }
        }
    }
}