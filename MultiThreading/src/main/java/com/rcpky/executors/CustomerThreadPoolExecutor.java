package com.rcpky.executors;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class CustomerThreadPoolExecutor {



    public static void main(String[] args) {

        CustomThreadFactory customThreadFactory = new CustomThreadFactory();
        CustomExceptionHandler customExceptionHandler = new CustomExceptionHandler();
        ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(2, 4, 5, TimeUnit.SECONDS,new ArrayBlockingQueue<>(2),customThreadFactory, customExceptionHandler);

        for (int i = 0; i < 7; i++) {
            threadPoolExecutor.submit(()->{
                try{
                    System.out.println(Thread.currentThread().getName() + " is executing task ");
                    Thread.sleep(2000);
                }catch (InterruptedException e){
                    e.printStackTrace();
                }
            });
        }

        threadPoolExecutor.shutdown();
    }

}
