package com.rcpky;

import com.rcpky.create.JoiningThread;
import com.rcpky.create.PrintNumber;
import com.rcpky.create.PrintNumberRunnable;
import com.rcpky.racecondition.Racer;

/**
 * Hello world!
 *
 */
public class App 
{
    public static void main( String[] args )
    {
        System.out.println( "Hello World!" );

//        PrintNumberRunnable printNumberRunnable = new PrintNumberRunnable();
//        Thread thread = new Thread(printNumberRunnable);
//        thread.start();
//
//        PrintNumber printNumber = new PrintNumber();
//        printNumber.start();


        JoiningThread joiningThread = new JoiningThread();
//        Thread thread1 = new Thread(joiningThread, "THREAD-A");

//        thread1.start();

//        try {
//            thread1.join();
//        } catch (InterruptedException e) {
//            // TODO Auto-generated catch block
//            e.printStackTrace();
//        }
//
//        Thread thread2 = new Thread(joiningThread, "THREAD-B");
//        thread2.start();
//
//        try {
//            thread2.join();
//        } catch (InterruptedException e) {
//            // TODO Auto-generated catch block
//            e.printStackTrace();
//        }

//        Thread thread3 = new Thread(joiningThread, "THREAD-C");
//        System.out.println(thread3.getName() + " : State before start : " + thread3.getState());
//        thread3.start();
//        System.out.println(thread3.getName() + " : State before start : " + thread3.getState());
//
//
//        Thread thread4 = new Thread(joiningThread, "THREAD-D");
//        System.out.println(thread4.getName() + " : State before start : " + thread4.getState());
//        thread4.start();
//        System.out.println(thread4.getName() + " : State before start : " + thread4.getState());

        Racer racer = new Racer();
        Thread racerThread = new Thread(racer);
        Thread racerThread2 = new Thread(racer);

        racerThread.start();
        racerThread2.start();

        try {
            racerThread.join();
            racerThread2.join();
        } catch (InterruptedException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }
}
