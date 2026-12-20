package com.github.chainoftrustlab.acapy.testing;

import com.github.chainoftrustlab.acapy.support.Wait;
import java.time.Duration;

public final class VirtualTime implements Wait.Time {
    private long nanos;

    @Override
    public synchronized long nanoTime() {
        return nanos;
    }

    @Override
    public synchronized void sleep(Duration duration) {
        nanos += duration.toNanos();
    }

    public synchronized Duration elapsed() {
        return Duration.ofNanos(nanos);
    }
}
