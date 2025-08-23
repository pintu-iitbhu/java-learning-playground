package com.rcpky.stampedlock;
import java.util.concurrent.locks.StampedLock;

public class StampedLockResource {
    int counter = 0;
    StampedLock stampedLock = new StampedLock();

    public void writer() {
        long stamp = stampedLock.writeLock();
        try {
            System.out.println(Thread.currentThread().getName() + " acquired write lock");
            Thread.sleep(1000);
            counter++;
            System.out.println(Thread.currentThread().getName() + " incremented counter to: " + counter);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            stampedLock.unlockWrite(stamp);
            System.out.println(Thread.currentThread().getName() + " releasing write lock");

        }
    }

    public int reader() {
        long stamp = stampedLock.readLock();
        try {
            System.out.println(Thread.currentThread().getName() + " acquired read lock");
            Thread.sleep(1000);
            System.out.println(Thread.currentThread().getName() + " read counter: " + counter);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            stampedLock.unlockRead(stamp);
        }
        System.out.println(Thread.currentThread().getName() + " releasing read lock");
        return counter;

    }
}
