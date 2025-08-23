package com.rcpky;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadPoolExample {


    private static void printNumber() {
        for (int i = 0; i < 5; i++) {
            try {
                Thread.sleep(500);
                System.out.println("Thread name: " + Thread.currentThread().getName() + " : " + i);

            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }


    public static void main(String[] args) {

        ExecutorService executorService= Executors.newFixedThreadPool(3);
        for (int i = 0; i < 5; i++) {
            executorService.execute(()->{
                printNumber();
            });
        }

        executorService.shutdown();
    }
}
