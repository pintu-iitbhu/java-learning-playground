package com.rcpky.volatility;

public class SharedDataWithoutVolatileVar {
    //this can be made volatile to avoid race condition
    boolean flag = false;

    public synchronized void writer() {
        flag = true;
        System.out.println("Writer set flag to true");
        notifyAll();
    }

    public synchronized void reader() {
        while (!flag) {
            try{
                System.out.println("Reader waiting for flag change");
                // busy waiting
                wait();
            }catch (InterruptedException e){
                throw new RuntimeException(e);
            }
        }
        System.out.println("Reader detected flag change");
        flag = false;
    }
}
