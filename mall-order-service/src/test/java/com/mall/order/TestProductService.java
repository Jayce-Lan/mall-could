package com.mall.order;

import com.mall.order.service.ProductService;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class TestProductService {
    private static final Logger log = LoggerFactory.getLogger(TestProductService.class);

    @Autowired
    private ProductService productService;

    /**
     * 测试乐观锁
     */
    @Test
    public void testDeductStockWithVersion() {
        for (int i = 0; i < 3; i++) {
            productService.deductStockWithVersion(1L, 1);
        }
        log.info("测试完毕...");
    }

    /**
     * 测试悲观锁
     */
    @Test
    public void testDeductStockWithPessimisticLock() {
        for (int i = 0; i < 3; i++) {
            productService.deductStockWithPessimisticLock(1L, 5);
        }
        log.info("测试完毕...");
    }
}
