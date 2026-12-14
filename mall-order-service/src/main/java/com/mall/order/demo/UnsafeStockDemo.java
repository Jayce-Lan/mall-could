package com.mall.order.demo;

/**
 * 模拟多线程库存扣件
 */
public class UnsafeStockDemo {

    private static int stock = 10000;

    public static final Object lock = new Object();

    public static final Object lockA = new Object();
    public static final Object lockB = new Object();

    public static void main(String[] args) throws InterruptedException {
//        new UnsafeStockDemo().fnNoLock();
        new UnsafeStockDemo().fnHasLock();
//        new UnsafeStockDemo().fnHasDoubleLock();
    }

    /**
     * 没有锁，直接多线程进行扣件，会导致最终结果异常
     * @throws InterruptedException
     */
    private void fnNoLock() throws InterruptedException {
        Thread[] threads = new Thread[100];

        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    stock--;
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

    /**
     * 单个锁，所有线程都需要等待这把锁释放才能继续执行。最终结果准确
     * @throws InterruptedException
     */
    private void fnHasLock() throws InterruptedException {
        Thread[] threads = new Thread[100];

        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    // 其他线程需要等同一把锁释放
                    synchronized (lock) {
                        stock--;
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

    /**
     * 多个锁，不同的锁可以被多个线程同时执行，因此最终结果依旧不准确
     * @throws InterruptedException
     */
    private void fnHasDoubleLock() throws InterruptedException {
        Thread[] threads = new Thread[100];

        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 50; j++) {
                    // 可以被两个线程同时执行，不是同一把锁
                    synchronized (lockA) {
                        stock--;
                    }
                    synchronized (lockB) {
                        stock--;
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
