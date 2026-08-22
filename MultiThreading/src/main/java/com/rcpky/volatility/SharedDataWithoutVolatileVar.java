package com.rcpky.volatility;

public class  SharedDataWithoutVolatileVar {
    //this can be made volatile to avoid race condition
    volatile boolean flag = false;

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

//System.out.println() is synchronized.
    public void readerAgain(){
        while (!flag) {
//            System.out.println("Reader waiting for flag change");
        }
        System.out.println("Reader detected flag change");
    }

    public void writerAgain(){
        flag = true;
        System.out.println("Writer set flag to true");
    }
}
