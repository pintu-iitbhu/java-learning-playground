package com.rcpky;

import java.text.SimpleDateFormat;
import java.util.Date;

public class DateFormatProblem implements Runnable{
    private static SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");


    @Override
    public void run() {
            try {
                for (int i = 0; i < 10; i++) {
                    Thread.sleep(500);
                    String date= "2025-08-18";
                    Date date1 = simpleDateFormat.parse(date);
                    System.out.println(Thread.currentThread().getName() + " -> " + date1);
                }
            } catch (Exception e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

    }

    public static void main(String[] args) {
        System.out.println(simpleDateFormat.format(new java.util.Date()));

        DateFormatProblem dateFormatProblem = new DateFormatProblem();

        Thread t1 = new Thread(dateFormatProblem);
        Thread t2 = new Thread(dateFormatProblem);
        t1.start();
        t2.start();
    }
}
