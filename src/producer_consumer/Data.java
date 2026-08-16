package producer_consumer;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Logger;

public class Data {
    private final int capacity;
    private final Queue<Integer> queue;
    private boolean inUse = false;
    private final Lock lock = new ReentrantLock();
    private final Condition producerWaitlist = lock.newCondition();
    private final Condition consumerWaitlist = lock.newCondition();
    private int totalPushed = 0;
    private int totalPopped = 0;
    private int maxSizeReached;
    private int producersBlocked = 0;
    private int consumersBlocked = 0;
    private static final Logger logger = Logger.getLogger(Data.class.getName());
    public Data(int capacity) {
        this.capacity = capacity;
        queue = new ArrayDeque<>(capacity);
        maxSizeReached = 0;
    }
    public void start() {
        lock.lock();
        inUse = true;
        lock.unlock();
        logger.fine("Data started");
    }
    public void finish() {
        lock.lock();
        inUse = false;
        consumerWaitlist.signalAll();
        lock.unlock();
        logger.fine("Data finished");
    }
    public boolean isInUse() {
        return inUse;
    }
    public boolean isEmpty() {
        return queue.isEmpty();
    }
    public boolean isFull() {
        return queue.size() == capacity;
    }
    public void addToProducerWaitlist() throws InterruptedException {
        producersBlocked++;
        producerWaitlist.await();
    }
    public void addToConsumerWaitlist() throws InterruptedException {
        consumersBlocked++;
        consumerWaitlist.await();
    }
    public void signalProducerWaitlist() {
        producerWaitlist.signal();
    }
    public void signalConsumerWaitlist() {
        consumerWaitlist.signal();
    }
    public void push(int val) {
        queue.add(val);
        totalPushed++;
        maxSizeReached = Math.max(maxSizeReached, queue.size());
    }
    public int pop() {
        totalPopped++;
        return queue.poll();
    }
    public void acquire() {
        lock.lock();
    }
    public void release() {
        lock.unlock();
    }
    public void printMetrics() {
        System.out.println("Max capacity reached: " + maxSizeReached);
        System.out.println("Total items produced: " + totalPushed);
        System.out.println("Total items popped: " + totalPopped);
        System.out.println("Calculated Backlog: " + (totalPushed - totalPopped));
        System.out.println("Queue size on exit: " + queue.size());
        System.out.println("Producers blocked: " + producersBlocked + " times");
        System.out.println("Consumers blocked: " + consumersBlocked + " times");
    }
}