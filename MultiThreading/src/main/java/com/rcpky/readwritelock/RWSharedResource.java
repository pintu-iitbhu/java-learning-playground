package com.rcpky.readwritelock;

import java.util.concurrent.locks.ReentrantReadWriteLock;

public class RWSharedResource {

    int counter = 0;

    public void writer(ReentrantReadWriteLock lock) {
            lock.writeLock().lock();
            try {
                System.out.println(Thread.currentThread().getName() + " acquired write lock");
                Thread.sleep(1000);
                counter++;
                System.out.println(Thread.currentThread().getName() + " incremented counter to: " + counter);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            } finally {
                lock.writeLock().unlock();
                System.out.println(Thread.currentThread().getName() + " releasing write lock");

            }
    }

    public int reader(ReentrantReadWriteLock lock) {
        lock.readLock().lock();
        try {
            System.out.println(Thread.currentThread().getName() + " acquired read lock");
            Thread.sleep(1000);
            System.out.println(Thread.currentThread().getName() + " read counter: " + counter);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.readLock().unlock();
        }
        System.out.println(Thread.currentThread().getName() + " releasing read lock");
        return counter;

    }
}
