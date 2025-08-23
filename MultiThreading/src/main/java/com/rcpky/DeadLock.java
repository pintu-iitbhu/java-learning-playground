package com.rcpky;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class DeadLock implements Runnable {
   private int counter1 = 0;
   private int counter2 = 0;

   ReentrantLock lock1 = new ReentrantLock(true);
   ReentrantLock lock2 = new ReentrantLock(true);
    ReentrantLock lock3 = new ReentrantLock(true);
    ReentrantLock lock4 = new ReentrantLock(true);




    public void incrementCounter1() {
        lock1.lock();
        try {
            counter1++;
            System.out.println(Thread.currentThread().getName() + " incremented counter1: " + counter1);
            Thread.sleep(500);
            try{
                lock2.lock();
                counter2++;
                System.out.println(Thread.currentThread().getName() + " incremented counter2: " + counter2);
            }finally {
                lock2.unlock();
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock1.unlock();
        }

    }

    public void incrementCounter2() {
        lock2.lock();
        try {
            counter2++;
            System.out.println(Thread.currentThread().getName() + " incremented counter2: " + counter2);
            Thread.sleep(500);
            try{
                lock1.lock();
                counter1++;
                System.out.println(Thread.currentThread().getName() + " incremented counter1: " + counter1);
            }finally {
                lock1.unlock();
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock2.unlock();
        }


    }

    //avoid deadlock
    public void  incrementCounters(){
        try{
            if (lock3.tryLock(100, TimeUnit.MILLISECONDS)){
                System.out.println(Thread.currentThread().getName() + " acquired lock3");

                Thread.sleep(50);

                if (lock4.tryLock(100, TimeUnit.MILLISECONDS)){
                    System.out.println(Thread.currentThread().getName() + " acquired lock4");
                    counter1++;
                    counter2++;
                    System.out.println(Thread.currentThread().getName() + " incremented counter1: " + counter1);
                    System.out.println(Thread.currentThread().getName() + " incremented counter2: " + counter2);
                }
            }else{
                System.out.println(Thread.currentThread().getName() + " failed to obtain lock");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }



    @Override
    public void run() {
        System.out.println("Thread name: " + Thread.currentThread().getName());
    }

    public static void main(String[] args) {
        DeadLock dl = new DeadLock();
        Thread t1 = new Thread(()->{
            while (true){
                dl.incrementCounter1();
            }
        });
        Thread t2 = new Thread(()->{
            while (true){
                dl.incrementCounter2();
            }
        });

        Thread t3 = new Thread(()->{
            while (true){
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                dl.incrementCounters();
            }
        },"THREAD-C");

        Thread t4 = new Thread(()->{
            while (true){
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                dl.incrementCounters();
            }
        }, "THREAD-D");
//        t1.start();
//        t2.start();
        t3.start();
        t4.start();
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }
}
