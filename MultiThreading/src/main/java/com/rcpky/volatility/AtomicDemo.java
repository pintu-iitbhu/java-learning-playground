package com.rcpky.volatility;

import java.util.concurrent.atomic.AtomicInteger;

public class AtomicDemo {

    private static AtomicInteger counter = new AtomicInteger(0);


    public  static void main(String[] args) throws InterruptedException {



        Runnable r= ()-> {
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            System.out.println("Counter value is " + counter.incrementAndGet());
        };

        Thread t1 = new Thread(r);
        Thread t2 = new Thread(r);



        t2.start();
        t1.start();

    }
}
