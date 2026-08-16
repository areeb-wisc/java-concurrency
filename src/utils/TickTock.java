package utils;

import java.util.concurrent.TimeUnit;

public class TickTock implements AutoCloseable {
    private final long tick;
    private final String caller;
    public TickTock(String caller) {
        this.caller = caller;
        this.tick = System.nanoTime();
    }
    @Override
    public void close() {
        long tock = System.nanoTime();
        long elapsed = TimeUnit.NANOSECONDS.toMicros(tock - tick);
        System.out.println(caller + ": " + elapsed + " microseconds");
    }
}
