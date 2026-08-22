package com.rcpky.create;

import java.util.concurrent.ThreadFactory;

public class CreateAndManageThreadDemo {

    public static  void main(String[] args) throws InterruptedException {


//        PrintNumber printNumber = new PrintNumber();
//        printNumber.start();

        // Moe Flexible way to separate task from thread that executes it
//        PrintNumberRunnable printNumberRunnable = new PrintNumberRunnable();
//        Thread thread = new Thread(printNumberRunnable);
//        thread.start();


        // Lambda Expression
        Thread thread1 = new Thread(() -> {
            System.out.println("Thread is running");
        });

        thread1.start();

        System.out.println("State of thread: "+ thread1.getState());

        Runnable runnable = () -> System.out.println("Print the runnable thread");
        Thread thread2 = new Thread(runnable);
        thread2.start();

        System.out.println("State of thread2: "+ thread2.getState());


        // Start() vs run()
        Thread thread3 = new Thread(() -> {
            System.out.println("Runing on: " + Thread.currentThread().getName());
        });

        Thread thread4 = new Thread(() -> {
            System.out.println("Runing on: " + Thread.currentThread().getName());
        });

        thread3.run();
        thread4.start();


        ThreadFactory threadFactory = runnable1 ->{
            Thread thread = new Thread(runnable1);

            thread.setName("payment-worker");

            return thread;
        };


    }
}
