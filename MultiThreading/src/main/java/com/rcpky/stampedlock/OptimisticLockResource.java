package com.rcpky.stampedlock;

import java.util.concurrent.locks.StampedLock;

public class OptimisticLockResource {
    int counter = 0;
    StampedLock stampedLock = new StampedLock();

    public void writer() {
        long stamp = stampedLock.tryOptimisticRead();
        try {
            System.out.println(Thread.currentThread().getName() + " acquired optimistic lock");
            Thread.sleep(1000);
            counter++;
            if (stampedLock.validate(stamp)) {
                System.out.println(Thread.currentThread().getName() + " incremented counter to: " + counter);
            }else {
                System.out.println(Thread.currentThread().getName() + " optimistic lock failed");
                counter--;
            }

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public int reader() {
        long stamp = stampedLock.writeLock();
        try {
            System.out.println(Thread.currentThread().getName() + " acquired write lock");
            Thread.sleep(1000);
            System.out.println(Thread.currentThread().getName() + " read counter: " + counter);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            stampedLock.unlockWrite(stamp);
        }
        System.out.println(Thread.currentThread().getName() + " releasing read lock");
        return counter;

    }

    public static void main(String[] args) {
        OptimisticLockResource sharedResource = new OptimisticLockResource();
        Thread t1 = new Thread(() -> {
            sharedResource.reader();
        }, "THREAD-A");


        Thread t3 = new Thread(() -> {
            sharedResource.reader();
        }, "THREAD-C");

        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 2; i++) {
                sharedResource.writer();
            }
        }, "THREAD-B");

        Thread t4 = new Thread(() -> {
            for (int i = 0; i < 2; i++) {
                sharedResource.writer();
            }
        }, "THREAD-D");

        Thread t5 = new Thread(() -> {
            sharedResource.reader();
        }, "THREAD-E");

        t1.start();
        t3.start();
        t2.start();
        t4.start();
        t5.start();
    }
}
