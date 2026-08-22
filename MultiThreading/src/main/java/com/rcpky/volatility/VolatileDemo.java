package com.rcpky.volatility;

public class VolatileDemo {
    public static void main(String[] args) {
        SharedDataWithoutVolatileVar data = new SharedDataWithoutVolatileVar();

        Thread writer = new Thread(() ->{
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            data.writerAgain();
        });
        Thread reader = new Thread(() -> data.readerAgain());

        reader.start();
        writer.start();
    }
}
