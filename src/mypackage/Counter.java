package mypackage;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Counter {
    private final AtomicInteger num;
    private final Lock lock = new ReentrantLock();
    private final Condition isOdd = lock.newCondition();
    private final Condition isEven = lock.newCondition();
    public Counter(Integer num) {
        this.num = new AtomicInteger(num);
    }
    public Condition getIsOdd() {
        return isOdd;
    }

    public Condition getIsEven() {
        return isEven;
    }

    public AtomicInteger getNum() {
        return num;
    }
    public void doLock() {
        lock.lock();
    }
    public void doUnlock() {
        lock.unlock();
    }
}
