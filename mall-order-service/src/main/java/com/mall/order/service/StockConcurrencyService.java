package com.mall.order.service;

import com.mall.order.dto.StockConcurrencyRequest;
import com.mall.order.vo.StockConcurrencyVO;

/**
 * 并发测试
 */
public interface StockConcurrencyService {
    StockConcurrencyVO testConcurrentDeduct(StockConcurrencyRequest request);
}
