package lock;

import java.util.ArrayDeque;
import java.util.Deque;

public class ThreadWaitlist {

    private final BasicReentrantLock mutex = new BasicReentrantLock();
    private final Deque<Thread> threads = new ArrayDeque<>();
    // the critical section is tiny, so it is OK to use a spin-lock here

    public ThreadWaitlist() {}

    public void add() {
        add(Thread.currentThread());
    }
    public void add(Thread thread) {
        mutex.lock();
        threads.add(thread);
        mutex.unlock();
    }
    public void removeFromEdge() {
        removeFromEdge(Thread.currentThread());
    }
    public void removeFromEdge(Thread thread) {
        mutex.lock();
        if (threads.isEmpty() || (threads.peek() != thread && threads.peekLast() != thread)) {
            mutex.unlock();
            throw new IllegalMonitorStateException();
        }
        if (threads.peek() == thread) {
            threads.remove();
        } else if (threads.peekLast() == thread) {
            threads.removeLast();
        }
        mutex.unlock();
    }
    public Thread peek() {
        mutex.lock();
        if (threads.isEmpty()) {
            mutex.unlock();
            return null;
        }
        Thread head = threads.peek();
        mutex.unlock();
        return head;
    }
    public boolean contains(Thread thread) {
        mutex.lock();
        boolean contains = threads.contains(thread);
        mutex.unlock();
        return contains;
    }
    public boolean isEmpty() {
        mutex.lock();
        boolean isEmpty = threads.isEmpty();
        mutex.unlock();
        return isEmpty;
    }
}