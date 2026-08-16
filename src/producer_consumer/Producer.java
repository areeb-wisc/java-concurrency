package producer_consumer;

import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Producer implements Runnable {
    private static final Logger logger = Logger.getLogger(Producer.class.getName());
    private final Random generator = new Random();
    private final Data data;
    public Producer(Data data) {
        this.data = data;
        logger.setLevel(Level.FINE);
    }
    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            data.doLock();
            logger.finest(Thread.currentThread().getName() + " acquired lock");
            try {
                while (data.isFull()) {
                    logger.finest(Thread.currentThread().getName() + " released lock and blocked itself");
                    data.addToProducerWaitlist();
                }
                logger.finest(Thread.currentThread().getName() + " acquired lock and unblocked itself");
                int val = 1; // generator.nextInt(100);
                data.push(1);
                logger.finer(Thread.currentThread().getName() + " produced " + val);
                data.signalConsumerWaitlist();
                logger.finest(Thread.currentThread().getName() + " signalled consumer waitlist");
            } catch (InterruptedException e) {
                logger.finest(Thread.currentThread().getName() + " returning on interrupt");
                return;
            } catch (Exception e) {
                System.out.println(e);
            } finally {
                logger.finest(Thread.currentThread().getName() + " released lock");
                data.doUnlock();
            }
        }
    }
}