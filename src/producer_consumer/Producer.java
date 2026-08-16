package producer_consumer;

import java.util.Random;

public class Producer implements Runnable {
    private final Random generator = new Random();
    private final Data data;
    public Producer(Data data) {
        this.data = data;
    }
    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            data.doLock();
            try {
                while (data.isFull()) {
                    data.getProducerWaitlist().await();
                }
                int val = generator.nextInt(100);
                data.push(val);
                System.out.println(Thread.currentThread().getName() + " produced " + val);
                data.getConsumerWaitlist().signal();
            } catch (InterruptedException e) {
                return;
            } catch (Exception e) {
                System.out.println(e);
            } finally {
                data.doUnlock();
            }
        }
    }
}