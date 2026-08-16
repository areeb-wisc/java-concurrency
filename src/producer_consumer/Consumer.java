package producer_consumer;

import java.util.logging.Logger;

public class Consumer implements Runnable {
    private static final Logger logger = Logger.getLogger(Consumer.class.getName());
    private final Data data;
    public Consumer(Data data) {
        this.data = data;
    }
    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            data.doLock();
            logger.finest(Thread.currentThread().getName() + " acquired lock");
            try {
                while (data.isEmpty() && data.isInUse()) {
                    logger.finest(Thread.currentThread().getName() + " released lock and blocked itself");
                    data.addToConsumerWaitlist();
                }
                logger.finest(Thread.currentThread().getName() + " acquired lock and unblocked itself");
                if (data.isEmpty()) {
                    logger.finest(Thread.currentThread().getName() + " returning on empty queue");
                    return;
                }
                int val = data.pop();
                logger.finer(Thread.currentThread().getName() + " consumed " + val);
                data.signalProducerWaitlist();
                logger.finest(Thread.currentThread().getName() + " signalled producer waitlist");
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