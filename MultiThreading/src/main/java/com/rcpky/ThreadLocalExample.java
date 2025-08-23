package com.rcpky;

public class ThreadLocalExample {

    private static  ThreadLocal<Integer> threadLoacalVariable = ThreadLocal.withInitial(()->0);

    public static void main(String[] args) {
        System.out.println("Thread local example");

        Thread thread1 = new Thread(()->{
            for(int i=0;i<5;i++){
                try {
                    Thread.sleep(500);
                    threadLoacalVariable.set(i);
                    System.out.println(Thread.currentThread().getName()+ " : "+threadLoacalVariable.get());
                } catch (InterruptedException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
        },"THREAD-A");

        Thread thread2 = new Thread(()->{
            for(int i=0;i<5;i++){
                try {
                    Thread.sleep(500);
                    threadLoacalVariable.set(i);
                    System.out.println(Thread.currentThread().getName()+ " : "+threadLoacalVariable.get());
                } catch (InterruptedException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
        }, "THREAD-B");

        thread1.start();
        thread2.start();
    }
}
