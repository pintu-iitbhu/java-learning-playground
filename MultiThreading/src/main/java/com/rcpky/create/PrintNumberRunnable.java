package com.rcpky.create;

public class PrintNumberRunnable implements Runnable {
    @Override
    public void run() {
        for (int i = 0; i < 5; i++) {
            System.out.println("Thread name: " + Thread.currentThread().getName() + " " + i);
        }
    }
}
