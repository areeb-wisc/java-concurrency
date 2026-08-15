package mypackage;

class Test {
    static void main() {
        int times = 100;
        Counter counter = new Counter(true, 0);
        Thread t1 = new Thread(new Odd(counter, (times + 1) / 2));
        Thread t2 = new Thread(new Even(counter, times / 2));
        t1.start();
        t2.start();
    }
}