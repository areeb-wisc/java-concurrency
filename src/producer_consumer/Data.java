package producer_consumer;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Data {
    private final int capacity;
    private final Queue<Integer> queue;
    private final Lock lock = new ReentrantLock();
    private final Condition producerWaitlist = lock.newCondition();
    private final Condition consumerWaitlist = lock.newCondition();
    private int totalPushed = 0;
    private int totalPopped = 0;
    private int maxSizeReached;
    private int producersBlocked = 0;
    private int consumersBlocked = 0;
    public Data(int capacity) {
        this.capacity = capacity;
        queue = new ArrayDeque<>(capacity);
        maxSizeReached = 0;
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
    public int getMaxSizeReached() {
        return maxSizeReached;
    }

    public int getProducersBlocked() {
        return producersBlocked;
    }
    public int getConsumersBlocked() {
        return consumersBlocked;
    }
    public int pop() {
        totalPopped++;
        return queue.poll();
    }
    public int getTotalPushed() {
        return totalPushed;
    }
    public int getTotalPopped() {
        return totalPopped;
    }
    public void doLock() {
        lock.lock();
    }
    public void doUnlock() {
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