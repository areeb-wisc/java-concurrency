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
    private int maxSizeReached;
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
    public Condition getProducerWaitlist() {
        return producerWaitlist;
    }
    public Condition getConsumerWaitlist() {
        return consumerWaitlist;
    }
    public void addToProducerWaitlist() throws InterruptedException {
        producerWaitlist.await();
    }
    public void addToConsumerWaitlist() throws InterruptedException {
        consumerWaitlist.await();
    }
    public void push(int val) {
        queue.add(val);
        maxSizeReached = Math.max(maxSizeReached, queue.size());
    }
    public int getMaxSizeReached() {
        return maxSizeReached;
    }
    public int pop() {
        return queue.poll();
    }
    public void doLock() {
        lock.lock();
    }
    public void doUnlock() {
        lock.unlock();
    }
}