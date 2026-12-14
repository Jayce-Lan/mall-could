package com.mall.order.demo;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 使用 AtomicInteger 保证线程安全操作
 */
public class AtomicStockDemo {
    public static final AtomicInteger stock = new AtomicInteger(10000);

    public static void main(String[] args) throws InterruptedException {
        Thread[] threads = new Thread[100];

        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    stock.decrementAndGet();
                }
            });
        }

        for (Thread thread : threads) {
            thread.start();
        }

        // 等待线程结束，才进入主线程，输出最终结果，否则主线程可能提前输出结果
        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("最终库存：" + stock.get());
    }
}
