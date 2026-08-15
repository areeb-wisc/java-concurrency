package mypackage;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Counter {
    private final AtomicBoolean isOdd;
    private final AtomicInteger num;
    private final Lock lock = new ReentrantLock();
    public Counter(Boolean isOdd, Integer num) {
        this.isOdd = new AtomicBoolean(isOdd);
        this.num = new AtomicInteger(num);
    }
    public int doCount() {
        lock.lock();
        int ret = num.incrementAndGet();
        isOdd.set(!isOdd.get());
        lock.unlock();
        return ret;
    }
    public Boolean getOdd() {
        return isOdd.get();
    }
}
