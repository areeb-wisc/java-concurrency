package odd_even;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Counter {
    private int num;
    private final Lock lock = new ReentrantLock();
    private final Condition oddWaitlist = lock.newCondition();
    private final Condition evenWaitlist = lock.newCondition();
    public Counter(Integer num) {
        this.num = num;
    }
    public void addToOddWaitlist() throws InterruptedException {
        oddWaitlist.await();
    }
    public void addToEvenWaitlist() throws InterruptedException {
        evenWaitlist.await();
    }
    public void signalOddWaitlist() {
        oddWaitlist.signal();
    }
    public void signalEvenWaitlist() {
        evenWaitlist.signal();
    }
    public boolean isOdd() {
        return num % 2 == 1;
    }
    public int getAndIncrement() {
        return num++;
    }
    public void acquire() {
        lock.lock();
    }
    public void release() {
        lock.unlock();
    }
}