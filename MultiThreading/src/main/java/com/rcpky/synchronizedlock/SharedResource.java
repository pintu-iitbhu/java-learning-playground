package com.rcpky.synchronizedlock;

import java.util.LinkedList;
import java.util.Queue;

public class SharedResource {

    private int maxSize;
    Queue<String> queue ;

    SharedResource(int maxSize){
        this.queue = new LinkedList<>();
        this.maxSize = maxSize;
    }

    public synchronized void producer(String item) {
        System.out.println(Thread.currentThread().getName() + ": acquired lock " + item);
        try{
            Thread.sleep(1000);
            while (queue.size() >= maxSize){
                System.out.println(Thread.currentThread().getName() + " Producer is waiting");
                wait();
            }
        }catch (InterruptedException e){
            throw new RuntimeException(e);
        }
        queue.add(item);
        System.out.println(Thread.currentThread().getName() + " Producer added item " + item);
        notifyAll();
        System.out.println(Thread.currentThread().getName() + " Producer is notifying");

        System.out.println(Thread.currentThread().getName() + ": releasing lock " + item);

    }

    public synchronized String consumer() {

        try{
            while (queue.size() == 0){
                System.out.println(Thread.currentThread().getName() + " Consumer is waiting");
                wait();
            }
        }catch (InterruptedException e){
            throw new RuntimeException(e);
        }
        String item = queue.remove();
        System.out.println(Thread.currentThread().getName() + " Consumer removed item " + item);
        notifyAll();
        System.out.println(Thread.currentThread().getName() + " Consumer is notifying");
        return item;
    }

    public static void main(String[] args) {
        SharedResource resource = new SharedResource(2);

        Thread t1 = new Thread(()->{
            for(int i=0;i<10;i++){
                resource.producer("Item "+i);
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }

            }
        });

        Thread t2 = new Thread(()->{
            for(int i=0;i<5;i++){
                resource.consumer();
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });

        t1.start();
        t2.start();


    }

}
