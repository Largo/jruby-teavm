package org.teavm.classlib.java.util.concurrent.locks;

import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * compat: java.util.concurrent.locks.ReentrantLock for TeaVM (missing in 0.16.0).
 *
 * Owner + hold count, no blocking: the browser build runs Ruby on one (green) thread, so a lock
 * that is held by a different thread is reported as a deadlock instead of parking, which keeps
 * every caller synchronous (TeaVM would otherwise turn the whole call graph into async code).
 */
public class TReentrantLock implements TLock {
    private Thread owner;
    private int holds;

    public TReentrantLock() {
    }

    public TReentrantLock(boolean fair) {
    }

    @Override
    public void lock() {
        Thread current = Thread.currentThread();
        if (owner == null || owner == current) {
            owner = current;
            holds++;
            return;
        }
        throw new IllegalMonitorStateException("lock held by another thread (TeaVM compat ReentrantLock does not block)");
    }

    @Override
    public void lockInterruptibly() throws InterruptedException {
        lock();
    }

    @Override
    public boolean tryLock() {
        Thread current = Thread.currentThread();
        if (owner == null || owner == current) {
            owner = current;
            holds++;
            return true;
        }
        return false;
    }

    @Override
    public boolean tryLock(long time, TimeUnit unit) throws InterruptedException {
        return tryLock();
    }

    @Override
    public void unlock() {
        if (owner != Thread.currentThread()) throw new IllegalMonitorStateException();
        if (--holds == 0) owner = null;
    }

    @Override
    public TCondition newCondition() {
        return new SimpleCondition(this);
    }

    public int getHoldCount() {
        return owner == Thread.currentThread() ? holds : 0;
    }

    public boolean isHeldByCurrentThread() {
        return owner == Thread.currentThread();
    }

    public boolean isLocked() {
        return owner != null;
    }

    public final boolean isFair() {
        return false;
    }

    public final boolean hasQueuedThreads() {
        return false;
    }

    public final boolean hasQueuedThread(Thread thread) {
        return false;
    }

    public final int getQueueLength() {
        return 0;
    }

    public int getWaitQueueLength(TCondition condition) {
        return 0;
    }

    public boolean hasWaiters(TCondition condition) {
        return false;
    }

    protected Thread getOwner() {
        return owner;
    }

    @Override
    public String toString() {
        return super.toString() + (owner == null ? "[Unlocked]" : "[Locked by thread " + owner.getName() + "]");
    }

    static final class SimpleCondition implements TCondition {
        private final TReentrantLock lock;

        SimpleCondition(TReentrantLock lock) {
            this.lock = lock;
        }

        @Override
        public void await() throws InterruptedException {
            throw new IllegalMonitorStateException("Condition.await would block forever (single-threaded TeaVM compat)");
        }

        @Override
        public void awaitUninterruptibly() {
            throw new IllegalMonitorStateException("Condition.await would block forever (single-threaded TeaVM compat)");
        }

        @Override
        public long awaitNanos(long nanosTimeout) {
            return 0;
        }

        @Override
        public boolean await(long time, TimeUnit unit) {
            return false;
        }

        @Override
        public boolean awaitUntil(Date deadline) {
            return false;
        }

        @Override
        public void signal() {
        }

        @Override
        public void signalAll() {
        }
    }
}
