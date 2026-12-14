package com.mall.order.demo;

public class ThreadDemo {
    public static void main(String[] args) {
        Thread thread = new Thread(() -> {
            System.out.println("当前线程: " + Thread.currentThread().getName());
        });

        // 表示启动新线程，而run不会启动新线程
        thread.start();
        thread.run();

        System.out.println("主线程: " + Thread.currentThread().getName());
    }
}
