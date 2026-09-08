package lock;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

public class BasicReentrantLock {
    private volatile long mutex;
    private int count;
    private VarHandle mutexFieldRef;
    public BasicReentrantLock() {
        mutex = 0;
        count = 0;
        try {
            mutexFieldRef = MethodHandles.lookup().findVarHandle(BasicReentrantLock.class, "mutex", long.class);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            System.out.println(e.getMessage());
        }
    }
    public void lock() {
        if (isLockedByCurrentThread()) {
            count++;
            return;
        }
        while (!mutexFieldRef.compareAndSet(this, 0, Thread.currentThread().threadId())) {}
        count = 1;
    }
    public void unlock() {
        if (!isLockedByCurrentThread()) throw new IllegalMonitorStateException();
        if (--count > 0) return;
        while (!mutexFieldRef.compareAndSet(this, Thread.currentThread().threadId(), 0)) {}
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