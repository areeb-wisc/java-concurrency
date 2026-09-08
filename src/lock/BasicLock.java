package lock;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

public class BasicLock {

    private volatile long mutex;
    private final VarHandle ref = MethodHandles.lookup().findVarHandle(BasicReentrantLock.class, "mutex", long.class);

    public BasicLock() throws NoSuchFieldException, IllegalAccessException {
        mutex = 0;
    }
    public void lock() {
        if (isLockedByCurrentThread()) throw new IllegalMonitorStateException();
        while (!ref.compareAndSet(this, 0, Thread.currentThread().threadId())) {}
    }
    public void unlock() {
        if (!isLockedByCurrentThread()) throw new IllegalMonitorStateException();
        while (!ref.compareAndSet(this, Thread.currentThread().threadId(), 0)) {}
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
