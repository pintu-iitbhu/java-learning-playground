package com.rcpky.reentrantlock;

import java.util.concurrent.locks.ReentrantLock;

public class SharedResource {

    private int counter = 0;


    public void incrementCounters(ReentrantLock lock) {
        lock.lock();
        try{
            System.out.println(Thread.currentThread().getName() + " acquired lock");
            Thread.sleep(1000);
            counter++;
            System.out.println(Thread.currentThread().getName() + " incremented counter to: " + counter);
        }catch (InterruptedException e){
            throw new RuntimeException(e);
        }finally {
            lock.unlock();
        }
        System.out.println(Thread.currentThread().getName() + " releasing lock");

    }
}
