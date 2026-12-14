package com.mall.order.demo;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Java中的线程池
 */
public class ThreadPoolDemo {
    public static void main(String[] args) {
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                2, // 核心线程数量
                4, // 最大线程数量
                60, // 非核心线程空闲存活时间
                TimeUnit.SECONDS, // 时间单位
                new ArrayBlockingQueue<>(10), // 任务队列
                Executors.defaultThreadFactory(), // 线程创建工厂
                new ThreadPoolExecutor.AbortPolicy() // 拒绝策略
        );

        for (int i = 0; i < 8; i++) {
            final int taskId = i;
            executor.execute(() -> {
                System.out.println("任务：" + taskId + "，线程：" + Thread.currentThread().getName());
            });
        }

        executor.shutdown();
    }
}
