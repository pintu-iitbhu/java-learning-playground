package com.rcpky;

import java.text.SimpleDateFormat;
import java.util.Date;

public class DateFormatWithThreadLocal implements Runnable{

    private static ThreadLocal<SimpleDateFormat> simpleDateFormatThreadLocal = ThreadLocal.withInitial(()->new SimpleDateFormat("yyyy-MM-dd"));


    @Override
    public void run() {
        try {
            for (int i = 0; i < 10; i++) {
                Thread.sleep(500);
                String date= "2025-08-18";
                Date date1 = simpleDateFormatThreadLocal.get().parse(date);
                System.out.println(Thread.currentThread().getName() + " -> " + date1);
            }
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }

    public static void main(String[] args) {
        DateFormatWithThreadLocal dateFormatWithThreadLocal = new DateFormatWithThreadLocal();
        Thread t1 = new Thread(dateFormatWithThreadLocal);
        Thread t2 = new Thread(dateFormatWithThreadLocal);
        t1.start();
        t2.start();
    }
}
