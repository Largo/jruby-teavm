package org.teavm.classlib.java.util.concurrent;

import java.util.concurrent.TimeUnit;

/** compat: java.util.concurrent.Semaphore for TeaVM (non-blocking: acquiring an unavailable permit fails). */
public class TSemaphore {
    private int permits;

    public TSemaphore(int permits) {
        this.permits = permits;
    }

    public TSemaphore(int permits, boolean fair) {
        this.permits = permits;
    }

    public void acquire() throws InterruptedException {
        acquire(1);
    }

    public void acquire(int n) throws InterruptedException {
        if (!tryAcquire(n)) throw new InterruptedException("Semaphore.acquire would block (single-threaded TeaVM compat)");
    }

    public void acquireUninterruptibly() {
        permits--;
    }

    public void acquireUninterruptibly(int n) {
        permits -= n;
    }

    public boolean tryAcquire() {
        return tryAcquire(1);
    }

    public boolean tryAcquire(int n) {
        if (permits >= n) {
            permits -= n;
            return true;
        }
        return false;
    }

    public boolean tryAcquire(long timeout, TimeUnit unit) throws InterruptedException {
        return tryAcquire(1);
    }

    public boolean tryAcquire(int n, long timeout, TimeUnit unit) throws InterruptedException {
        return tryAcquire(n);
    }

    public void release() {
        permits++;
    }

    public void release(int n) {
        permits += n;
    }

    public int availablePermits() {
        return permits;
    }

    public int drainPermits() {
        int p = permits;
        permits = 0;
        return p;
    }
}
