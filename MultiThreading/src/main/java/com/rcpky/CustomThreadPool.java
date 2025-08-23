package com.rcpky;

import java.util.concurrent.*;

public class CustomThreadPool {
    public static void main(String[] args) {
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                2,               // corePoolSize
                4,               // maximumPoolSize
                10,              // keepAliveTime
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(2),  // workQueue (capacity 2)
                Executors.defaultThreadFactory(),
                new ThreadPoolExecutor.CallerRunsPolicy()  // rejection policy
        );

        for (int i = 1; i <= 10; i++) {
            int taskId = i;
            executor.execute(() -> {
                System.out.println(Thread.currentThread().getName() +
                        " is executing task " + taskId);
                try { Thread.sleep(2000); } catch (InterruptedException e) {}
            });
        }

        executor.shutdown();
    }
}

