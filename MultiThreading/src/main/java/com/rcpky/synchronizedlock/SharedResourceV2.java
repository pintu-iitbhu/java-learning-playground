package com.rcpky.synchronizedlock;

public class SharedResourceV2 {

    private static int  counter = 0;

    // if i put static synchronized here it will gut class level lock
    public synchronized void increment() {
        try{
            System.out.println(Thread.currentThread().getName() + " acquired lock");
            Thread.sleep(1000);
            counter++;
            System.out.println(Thread.currentThread().getName() + " incremented counter to: " + counter);

        }catch (InterruptedException e){
            throw new RuntimeException(e);
        }
        System.out.println(Thread.currentThread().getName() + " releasing lock");
    }

}
