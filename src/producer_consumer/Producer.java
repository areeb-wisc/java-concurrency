package producer_consumer;

import java.util.Random;
import java.util.logging.Logger;

public class Producer implements Runnable {
    private static final Logger logger = Logger.getLogger(Producer.class.getName());
    private final Random generator = new Random();
    private final Data data;
    private static final String threadName = Thread.currentThread().getName();
    public Producer(Data data) {
        this.data = data;
    }
    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            data.acquire();
            logger.finest(threadName + " acquired lock");
            try {
                while (data.isFull()) {
                    logger.finest(threadName + " released lock and blocked itself");
                    data.addToProducerWaitlist();
                    logger.finest(threadName + " acquired lock and unblocked itself");
                }
                int val = 1; // generator.nextInt(100);
                data.push(1);
                logger.finer(threadName + " produced " + val);
                data.signalConsumerWaitlist();
                logger.finest(threadName + " signalled consumer waitlist");
            } catch (InterruptedException e) {
                logger.finest(threadName + " returning on interrupt");
                return;
            } catch (Exception e) {
                logger.fine(threadName + e.getMessage());
            } finally {
                logger.finest(threadName + " released lock");
                data.release();
            }
        }
    }
}