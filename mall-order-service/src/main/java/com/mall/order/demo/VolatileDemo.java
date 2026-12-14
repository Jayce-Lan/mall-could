package com.mall.order.demo;

/**
 * volatile 关键字
 * 使用 volatile 可以保证线程 B 对 running 的修改能够及时被其他线程观察到。
 * 但是，使用volatile声明的变量并不能保证原子性
 */
public class VolatileDemo {
    private static volatile boolean running = true;

    public static void main(String[] args) throws InterruptedException {
        Thread thread = new Thread(() -> {
            while (running) {
                System.out.println("程序执行中...");
            }

            System.out.println("线程结束...");
        });

        thread.start();
        Thread.sleep(1000);
        running = false;
    }
}
