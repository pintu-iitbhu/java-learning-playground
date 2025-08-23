package com.rcpky.synchronizedlock;

public class StopSuspendResume {


    public static void main(String[] args) throws InterruptedException {

        SharedResource sharedResource = new SharedResource(10);

        Thread t1 = new Thread(()->{
            for(int i=0;i<5;i++){
                sharedResource.producer("Item "+i);
            }
        },"THREAD-A");

        Thread t2 = new Thread(()->{
            for(int i=5;i<10;i++){
                sharedResource.producer("Item "+i);
            }
        },"THREAD-B");

        t1.start();
        t2.start();

        // here you can suspend or resume threads
        t2.setPriority(Thread.MAX_PRIORITY);
        t1.setPriority(Thread.MIN_PRIORITY);

        System.out.println("Main Thread is waiting");
        t1.join();
        t2.join();
        System.out.println("Main Thread is done");
    }
}
