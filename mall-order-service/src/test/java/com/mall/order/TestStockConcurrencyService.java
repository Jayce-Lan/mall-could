package com.mall.order;

import com.alibaba.fastjson2.JSON;
import com.mall.order.dto.StockConcurrencyRequest;
import com.mall.order.service.StockConcurrencyService;
import com.mall.order.vo.StockConcurrencyVO;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class TestStockConcurrencyService {
    private static final Logger log = LoggerFactory.getLogger(TestStockConcurrencyService.class);
    @Autowired
    private StockConcurrencyService stockConcurrencyService;

    @Test
    public void testTestConcurrentDeduct() {
        StockConcurrencyRequest request = new StockConcurrencyRequest();
        request.setProductId(1L);
        request.setRequestCount(20);
        request.setQuantity(1);

        StockConcurrencyVO stockConcurrencyVO = stockConcurrencyService.testConcurrentDeduct(request);
        log.info("调用结束... {}", JSON.toJSONString(stockConcurrencyVO));
    }
}
