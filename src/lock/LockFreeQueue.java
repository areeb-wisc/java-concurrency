package lock;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

// BROKEN - class is not working
// TODO (Areeb): Understand Michael-Scott algorithm
public class LockFreeQueue<T> {

    private static class Node<T> {
        T data;
        volatile Node<T> next;
        public Node(T data) {
            this.data = data;
            next = null;
        }
    }

    private volatile Node<T> head;
    private volatile Node<T> tail;
    private volatile Node<T> dummy;
    private static VarHandle headRef;
    private static VarHandle tailRef;
    private static VarHandle nextRef;

    static {
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            headRef = lookup.findVarHandle(LockFreeQueue.class, "head", Node.class);
            tailRef = lookup.findVarHandle(LockFreeQueue.class, "tail", Node.class);
            nextRef = lookup.findVarHandle(Node.class, "next", Node.class);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            System.out.println(e.getMessage());
        }
    }

    public LockFreeQueue() {
        dummy = new Node<>(null);
        head = dummy;
        tail = dummy;
    }

    public void enqueue(T data) {
        Node<T> node = new Node<>(data);
        while (true) {
            if (head.next == null) { // empty queue
                // first update head
                if (headRef.compareAndSet(this, dummy, node)) {
                    // then update tail
                    tailRef.compareAndSet(this, dummy, node);
                    return;
                }
                // threads which failed to update head try to fix inconsistent state
                Node<T> currHead = head; // should not be null at this point
                tailRef.compareAndSet(this, dummy, currHead);
                continue;
            }
            Node<T> currTail = tail;
            Node<T> currTailNext = currTail.next;
            if (currTailNext != null) { // try to fix inconsistent state
                tailRef.compareAndSet(this, currTail, currTailNext);
                continue;
            }
            // in consistent state now, try and append
            if (nextRef.compareAndSet(currTail, null, node)) {
                // appended successfully, try to update tail
                tailRef.compareAndSet(this, currTail, node);
                break; // even if update failed, some other thread will fix it
            }
        }
    }
    public T dequeue() {
        while (true) {
            if (head.next == null) { // empty queue
                return null;
            }
            Node<T> currHead = head;
            Node<T> currHeadNext = currHead.next;
            T value = currHeadNext.data;
            if (nextRef.compareAndSet(currHead, currHeadNext, currHeadNext.next)) {
                if (currHead.next == null) { // empty queue
                    tailRef.compareAndSet(this, currHeadNext, dummy);
                }
                return value;
            }
        }
    }
}
