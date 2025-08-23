package com.rcpky.reentrantlock;

import java.util.concurrent.locks.ReentrantLock;

public class ReenTrantLock {

    public static void main(String[] args) throws InterruptedException {
        ReentrantLock lock = new ReentrantLock(true);
        SharedResource sharedResource = new SharedResource();
        Thread t1 = new Thread(()->{
            for(int i=0;i<10;i++){
                sharedResource.incrementCounters(lock);
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });

        SharedResource sharedResource2 = new SharedResource();
        Thread t2 = new Thread(()->{
            for(int i=0;i<10;i++){
                sharedResource2.incrementCounters(lock);
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });

        t1.start();
        t2.start();
    }
}
