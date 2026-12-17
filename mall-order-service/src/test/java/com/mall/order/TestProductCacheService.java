package com.mall.order;

import com.alibaba.fastjson2.JSON;
import com.mall.order.entity.ProductEntity;
import com.mall.order.service.ProductCacheService;
import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Log4j2
public class TestProductCacheService {
    @Autowired
    private ProductCacheService productCacheService;

    @Test
    public void testGetProductWithMutex() {
        for (int i = 0; i < 5; i++) {
            ProductEntity productWithMutex = productCacheService.getProductWithMutex(1L);
            log.info("获取商品成功：", JSON.toJSONString(productWithMutex));
        }
    }
}
