package com.rcpky.racecondition;

import java.util.concurrent.locks.ReentrantLock;

public class Racer implements Runnable {

    private ReentrantLock lock = new ReentrantLock(true);

    public static int counter = 0;

    public void increment() {
        counter++;
    }

    @Override
    public void run() {
        for (int i = 0; i < 2000; i++) {
            try {
                lock.lock();
                increment();
            } finally {
                lock.unlock();
            }
        }
    }

    public static void main(String[] args) {
        Racer racer = new Racer();
        Thread racerThread1 = new Thread(racer, "Thread-A");
        Thread racerThread2 = new Thread(racer, "Thread-B");

        racerThread1.start();
        racerThread2.start();

        try {
            racerThread1.join();
            racerThread2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Final Counter: " + counter);
    }
}
