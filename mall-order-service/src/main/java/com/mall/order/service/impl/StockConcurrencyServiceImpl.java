package com.mall.order.service.impl;

import com.mall.order.dto.StockConcurrencyRequest;
import com.mall.order.entity.ProductEntity;
import com.mall.order.mapper.ProductMapper;
import com.mall.order.service.ProductService;
import com.mall.order.service.StockConcurrencyService;
import com.mall.order.vo.StockConcurrencyVO;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
public class StockConcurrencyServiceImpl implements StockConcurrencyService {
    private static final Logger log = LoggerFactory.getLogger(StockConcurrencyServiceImpl.class);

    private final ProductMapper productMapper;

    private final ProductService productService;

    private final ThreadPoolExecutor mallExecutor;

    /**
     * 本段代码含义：
     * 1. 创建 requestCount 个并发任务。
     * 2. 每个任务先进入 ready 等待。
     * 3. 等待所有任务准备完成。
     * 4. 统一释放 start。
     * 5. 每个任务调用真正的库存扣减 Service。
     * 6. 统计成功数量和失败数量。
     * 7. 等待所有任务结束。
     * 8. 再查询数据库中的最终库存。
     * @param request 用户传入的商品+扣减数量
     * @return 返回最终结果
     * @throws IllegalAccessException
     */
    @Override
    public StockConcurrencyVO testConcurrentDeduct(StockConcurrencyRequest request) {
        // 1. 校验请求
        if (request == null
                || request.getProductId() == null
                || request.getRequestCount() == null
                || request.getQuantity() == null
                || request.getRequestCount() <= 0
                || request.getQuantity() <= 0) {

            throw new IllegalArgumentException("并发测试参数不合法");
        }

        int requestCount = request.getRequestCount();
        int quantity = request.getQuantity();

        if (requestCount > 100) {
            throw new IllegalArgumentException("本地测试并发请求数量不能超过100");
        }

        // 2. 查询商品，记录初始库存
        ProductEntity product = productMapper.selectById(request.getProductId());

        if (product == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        if (product.getStock() == null) {
            throw new IllegalArgumentException("商品库存不能为空");
        }

        int initialStock = product.getStock();

        // 3. 创建同步工具
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(requestCount);

        // 4. 使用原子变量统计结果
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        // 5. 提交并发任务
        for (int i = 0; i < requestCount; i++) {
            final int taskId = i + 1;
            try {
                mallExecutor.execute(() -> {
                    try {
                        // 所有已经成功提交的任务统一等待释放
                        start.await();

                        log.info("并发任务开始，taskId = {}, thread = {}", taskId, Thread.currentThread().getName());

                        // 调用已有的库存扣减业务
                        productService.deductStock(request.getProductId(), quantity);

                        successCount.incrementAndGet();
                        log.info("并发扣减成功，taskId = {}, thread = {}", taskId, Thread.currentThread().getName());
                        log.info("当前 successCount {}", successCount.get());
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        failCount.incrementAndGet();
                        log.error("并发任务被中断, taskId = {}", taskId, e);
                    } catch (Exception e) {
                        // 库存不足、商品状态不符合等业务失败
                        failCount.incrementAndGet();
                        log.error("并发任务扣减失败，taskId = {}, 原因 = {}", taskId, e);
                    } finally {
                        // 无论成功还是失败，都必须通知完成计数器
                        done.countDown();
                    }
                });
            } catch (RejectedExecutionException e) {
                // 线程池拒绝任务时，该任务没有进入工作线程，因此需要在提交线程中完成对应计数
                failCount.incrementAndGet();
                done.countDown();
                log.error("线程池拒绝并发任务，taskId = {}", taskId, e);
            }
        }

        // 6. 释放已经提交的任务
        start.countDown();

        // 7. 等待任务完成
        try {
            done.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("并发测试被中断", e);
        }

        // 8. 查询最终库存
        ProductEntity finalProduct = productMapper.selectById(request.getProductId());

        if (finalProduct == null || finalProduct.getStock() == null) {
            throw new IllegalArgumentException("无法获取商品最终库存");
        }

        int finalStock = finalProduct.getStock();

        // 9. 计算理论库存
        int expectedStock = initialStock - successCount.get() * quantity;

        // 10. 组装返回结果
        StockConcurrencyVO result = new StockConcurrencyVO();
        result.setRequestCount(requestCount);
        result.setSuccessCount(successCount.get());
        result.setFailCount(failCount.get());
        result.setInitialStock(initialStock);
        result.setFinalStock(finalStock);
        result.setExpectedStock(expectedStock);

        log.info("并发测试完成...");

        return result;
    }
}
