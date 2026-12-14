package com.mall.order.demo;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Java 中的显式锁
 */
public class LockStockDemo {
    private static int stock = 10000;

    public static final ReentrantLock lock = new ReentrantLock();

    public static void main(String[] args) throws InterruptedException {
        Thread[] threads = new Thread[100];

        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    lock.lock();
                    try {
                        stock--;
                    } finally {
                        // 如果执行临界区时出现异常，而没有释放锁，其他线程可能一直无法进入。因此需要finally释放
                        lock.unlock();
                    }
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

        System.out.println("最终库存：" + stock);
    }
}
