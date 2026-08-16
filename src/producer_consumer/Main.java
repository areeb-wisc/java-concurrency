package producer_consumer;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {
    static void setLogLevel(Level level) {
        Logger root = Logger.getLogger("");
        for (var h : root.getHandlers()) {
            h.setLevel(level);
        }
        Logger.getLogger(Main.class.getPackageName()).setLevel(level);
    }
    static void main() throws InterruptedException {
        setLogLevel(Level.INFO);
        final Logger logger = Logger.getLogger(Main.class.getName());
        int runtime_sec = 1, capacity = 1000, producers = 10, consumers = 1;
        Data data = new Data(capacity);
        try (ScheduledExecutorService producerService = new ScheduledThreadPoolExecutor(producers);
             ScheduledExecutorService consumerService = new ScheduledThreadPoolExecutor(consumers)) {
            data.start();
            for (int i = 0; i < producers; i++) {
                producerService.submit(new Producer(data));
            }
            logger.fine("Producers started");
            for (int i = 0; i < consumers; i++) {
                consumerService.submit(new Consumer(data));
            }
            logger.fine("Consumers started");
            Thread.sleep(runtime_sec * 1_000);
            producerService.shutdownNow();
            logger.fine("Producers shutdown");
            producerService.awaitTermination(runtime_sec * 2, TimeUnit.SECONDS);
            logger.fine("Producers terminated");
            data.finish();
            consumerService.shutdown();
            logger.fine("Consumers shutdown");
            consumerService.awaitTermination(runtime_sec * 2, TimeUnit.SECONDS);
            logger.fine("Consumers terminated");
        }
        System.out.println("Capacity: " + capacity);
        System.out.println("Producers: " + producers);
        System.out.println("Consumers: " + consumers);
        System.out.println("Runtime: " + runtime_sec + " sec");
        data.printMetrics();
    }
}