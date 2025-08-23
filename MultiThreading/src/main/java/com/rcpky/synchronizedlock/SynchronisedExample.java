package com.rcpky.synchronizedlock;

public class SynchronisedExample {

    public static void main(String[] args) {
        SharedResourceV2 instance = new SharedResourceV2();
        Thread t1 = new Thread(()->{
            instance.increment();
        });
        SharedResourceV2 instance2 = new SharedResourceV2();
        Thread t2 = new Thread(()->{
            instance2.increment();
        });
        t1.start();
        t2.start();
    }
}
