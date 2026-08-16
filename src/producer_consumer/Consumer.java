package producer_consumer;

import java.util.logging.Logger;

public class Consumer implements Runnable {
    private static final Logger logger = Logger.getLogger(Consumer.class.getName());
    private final Data data;
    private static final String threadName = Thread.currentThread().getName();
    public Consumer(Data data) {
        this.data = data;
    }
    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            data.doLock();
            logger.finest(threadName + " acquired lock");
            try {
                while (data.isEmpty() && data.isInUse()) {
                    logger.finest(threadName + " released lock and blocked itself");
                    data.addToConsumerWaitlist();
                    logger.finest(threadName + " acquired lock and unblocked itself");
                }
                if (data.isEmpty()) {
                    logger.finest(threadName + " returning on empty queue");
                    return;
                }
                int val = data.pop();
                logger.finer(threadName + " consumed " + val);
                data.signalProducerWaitlist();
                logger.finest(threadName + " signalled producer waitlist");
            } catch (InterruptedException e) {
                logger.finest(threadName + " returning on interrupt");
                return;
            } catch (Exception e) {
                logger.fine(threadName + e.getMessage());
            } finally {
                logger.finest(threadName + " released lock");
                data.doUnlock();
            }
        }
    }
}