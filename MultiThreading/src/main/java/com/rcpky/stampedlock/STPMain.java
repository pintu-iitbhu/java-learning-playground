package com.rcpky.stampedlock;

public class STPMain {

    public static void main(String[] args) {
        StampedLockResource sharedResource = new StampedLockResource();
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
