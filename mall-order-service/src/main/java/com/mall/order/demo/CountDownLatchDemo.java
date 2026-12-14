package com.mall.order.demo;

import java.util.concurrent.CountDownLatch;

public class CountDownLatchDemo {
    public static void main(String[] args) throws InterruptedException {
        int threadCount = 5;

        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);

        System.out.println("开始执行...");

        for (int i = 0; i < threadCount; i++) {
            final int taskId = i;

            new Thread(() -> {
                try {
                    ready.countDown();
                    start.await();
                    System.out.println("任务开始：" + taskId);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            }).start();

            ready.await();
            System.out.println("所有线程准备完成");
            start.countDown();
            done.await();
            System.out.println("所有任务执行结束");
        }
    }
}
