package producer_consumer;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;

public class Main {
    static void main() throws InterruptedException {
        int runtime_sec = 1, capacity = 5, producers = 5, consumers = 1;
        Data data = new Data(capacity);
        try (ScheduledExecutorService producerService = new ScheduledThreadPoolExecutor(producers);
             ScheduledExecutorService consumerService = new ScheduledThreadPoolExecutor(consumers)) {
            for (int i = 0; i < producers; i++) {
                producerService.submit(new Producer(data));
            }
            for (int i = 0; i < consumers; i++) {
                consumerService.submit(new Consumer(data));
            }
            Thread.sleep(runtime_sec * 1_000);
            producerService.shutdownNow();
            consumerService.shutdownNow();
        }
        System.out.println("Capacity: " + capacity);
        System.out.println("Producers: " + producers);
        System.out.println("Consumers: " + consumers);
        System.out.println("Runtime: " + runtime_sec + " sec");
        System.out.println("Max capacity reached: " + data.getMaxSizeReached());
    }
}