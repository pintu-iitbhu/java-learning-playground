package com.rcpky.create;

public class JoiningThread implements Runnable {

    @Override
    public void run() {
        for (int i = 0; i < 5; i++) {
            try {
                System.out.println(Thread.currentThread().getName() + " : State : " + Thread.currentThread().getState());
                System.out.println("Thread name: " + Thread.currentThread().getName() + " " + i);
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

        }
    }
}
