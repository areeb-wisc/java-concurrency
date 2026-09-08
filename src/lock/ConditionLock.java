package lock;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.concurrent.locks.LockSupport;

// TODO (Areeb): Lock working, add interrupt handling
public class ConditionLock {

    static class Condition {
        private final ConditionLock lock;
        private final ThreadWaitlist conditionWaitlist;
        private Condition(ConditionLock lock) {
            this.lock = lock;
            conditionWaitlist = new ThreadWaitlist();
        }
        public void await() {
            if (!lock.isLockedByCurrentThread()) {
                throw new IllegalMonitorStateException();
            }
            conditionWaitlist.add(); // add to condition waitlist
            lock.unlock(); // release lock
            // This is an edge case, say T1 has the lock, and this thread is T2
            // T2 calls lock(), adds itself to default waitlist, context switches
            // before entering CAS while loop, T1 calls unlock(T2), which sets
            // a permit on T2 so the next park() will return immediately
            // context switched again, now T2 acquires lock in first CAS loop
            // having never entered the loop body, permit still set on T2
            // T2 calls await(), adds itself to condition waitlist, but a
            // simple park() will immediately return, since T2 has the permit set.
            // Thus do it in a loop, which parks T2 on the second turn in worst case,
            // signal removes it from the condition waitlist, and unparks it,
            // on getting scheduled again, this while loop exits and T2 calls lock()
            while (conditionWaitlist.contains(Thread.currentThread())) {
                LockSupport.park(); // wait until signaled
            }
            lock.lock(); // reacquire lock
        }
        public void signal() {
            Thread toUnpark = conditionWaitlist.peek();
            if (toUnpark != null) {
                conditionWaitlist.removeFromEdge(toUnpark);
                LockSupport.unpark(toUnpark);
            }
        }
        public void signalAll() {
            while (!conditionWaitlist.isEmpty()) {
                signal();
            }
        }
    }

    private int count;
    private volatile long mutex;
    private VarHandle mutexFieldRef;
    private final ThreadWaitlist defaultWaitlist = new ThreadWaitlist();

    public ConditionLock() {
        mutex = 0;
        count = 0;
        try {
            mutexFieldRef = MethodHandles.lookup().findVarHandle(ConditionLock.class, "mutex", long.class);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            System.out.println(e.getMessage());
        }
    }
    public void lock() {
        lock(Thread.currentThread());
    }
    public void lock(Thread thread) {
        if (isLockedByThread(thread.threadId())) {
            count++;
            return;
        }
        // If context switch happens just before park(), and another thread calls unpark(),
        // and then this thread gets parked, it sleeps forever having missed the signal
        // To avoid this, unpark() flips a flag internally, park() first checks that flag
        // If flag is set, it aborts the sleep and returns immediately
        // In this special case, this thread gets added and immediately removed from tail
        // In all other cases, it stays in queue, and eventually exits from head
        defaultWaitlist.add(thread); // critical
        while (!mutexFieldRef.compareAndSet(this, 0, thread.threadId())) {
            LockSupport.park(); // aborts if missed unpark()
        } // has lock at this point
        defaultWaitlist.removeFromEdge(thread); // remove from head or tail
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
    public Condition newCondition() {
        return new Condition(this);
    }
    public boolean isLocked() {
        return mutex > 0;
    }
    public boolean isLockedByCurrentThread() {
        return mutex == Thread.currentThread().threadId();
    }
    public boolean isLockedByThread(long threadId) {
        return mutex == threadId;
    }
}