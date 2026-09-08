package lock;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.concurrent.locks.LockSupport;

public class WaitfulReentrantLock {

    private volatile long mutex;
    private int count;
    private VarHandle mutexFieldRef;
    private final ThreadWaitlist defaultWaitlist = new ThreadWaitlist();

    public WaitfulReentrantLock() {
        mutex = 0;
        count = 0;
        try {
            mutexFieldRef = MethodHandles.lookup().findVarHandle(WaitfulReentrantLock.class, "mutex", long.class);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            System.out.println(e.getMessage());
        }
    }
    public void lock() {
        if (isLockedByCurrentThread()) {
            count++;
            return;
        }
        // If context switch happens just before park(), and another thread calls unpark(),
        // and then this thread gets parked, it sleeps forever having missed the signal
        // To avoid this, unpark() flips a flag internally, park() first checks that flag
        // If flag is set, it aborts the sleep and returns immediately
        // In this special case, this thread gets added and immediately removed from tail
        // In all other cases, it stays in queue, and eventually exits from head
        defaultWaitlist.add(); // critical
        while (!mutexFieldRef.compareAndSet(this, 0, Thread.currentThread().threadId())) {
            LockSupport.park(); // aborts if missed unpark()
        } // has lock at this point
        defaultWaitlist.removeFromEdge(); // remove from head or tail
        count = 1;
    }
    public void unlock() {
        if (!isLockedByCurrentThread()) {
            throw new IllegalMonitorStateException();
        }
        if (--count > 0) {
            return;
        }
        if (!mutexFieldRef.compareAndSet(this, Thread.currentThread().threadId(), 0)) {
            throw new IllegalMonitorStateException();
        }
        Thread toUnpark = defaultWaitlist.peek();
        if (toUnpark != null) {
            LockSupport.unpark(toUnpark);
        }
    }
    public boolean isLocked() {
        return mutex > 0;
    }
    public boolean isLockedByCurrentThread() {
        return mutex == Thread.currentThread().threadId();
    }
    public boolean isLockedByThread(int threadId) {
        return mutex == threadId;
    }
}