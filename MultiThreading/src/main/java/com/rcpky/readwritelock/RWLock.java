package com.rcpky.readwritelock;

import java.util.concurrent.locks.ReentrantReadWriteLock;

public class RWLock {

    public static void main(String[] args) throws InterruptedException {
        ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
        RWSharedResource sharedResource = new RWSharedResource();
        Thread t1 = new Thread(()->{
            sharedResource.reader(lock);
        },"THREAD-A");

        RWSharedResource sharedResource2 = new RWSharedResource();
        Thread t3 = new Thread(()->{
            sharedResource2.reader(lock);
        },"THREAD-C");

        Thread t2 = new Thread(()->{
            for(int i=0;i<2;i++){
                sharedResource.writer(lock);
            }
        },"THREAD-B");

        Thread t4 = new Thread(()->{
            for(int i=0;i<2;i++){
                sharedResource2.writer(lock);
            }
        },"THREAD-D");

        Thread t5 = new Thread(()->{
            sharedResource.reader(lock);
        },"THREAD-E");

        t1.start();
        t3.start();
        t2.start();
        t4.start();
        t5.start();
    }
}
