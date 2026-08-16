package producer_consumer;

public class Consumer implements Runnable {
    private final Data data;
    public Consumer(Data data) {
        this.data = data;
    }
    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            data.doLock();
            try {
                while (data.isEmpty() && data.isInUse()) {
                    data.addToConsumerWaitlist();
                }
                if (data.isEmpty()) {
                    return;
                }
                data.pop();
//                System.out.println(Thread.currentThread().getName() + " consumed " + data.pop());
                data.signalProducerWaitlist();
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