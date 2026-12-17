package com.mall.order;

import com.mall.order.service.RedisService;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class TestRedisService {
    private final Logger log = LoggerFactory.getLogger(TestRedisService.class);

    @Autowired
    private RedisService redisService;

    @Test
    public void testSet() {
        redisService.set("test:name", "tom");
        log.info("set设置成功...");
        String redisKeyName = redisService.get("test:name");
        log.info("设置结果: {}", redisKeyName);

        redisService.set("test:timeouName", "Time out", 60);
        log.info("set time out设置成功...");
        String redisKeyName2 = redisService.get("test:timeouName");
        log.info("设置结果: {}", redisKeyName2);
    }

    @Test
    public void testDeleteAndExists() {
        redisService.set("test:name", "tom");
        log.info("set设置成功...");
        Boolean delete = redisService.delete("test:name");
        log.info("删除成功...结果：{}", delete);
        redisService.set("test:testExists", "testExists", 2);
        log.info("set设置成功...");
        Long expire = redisService.getExpire("test:testExists");
        log.info("getExpire 结果 {}", expire);
        Boolean exists = redisService.exists("test:testExists");
        log.info("test:testExists 存在状态: {}", exists);
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            log.error("异常: {}", e);
        }
        expire = redisService.getExpire("test:testExists");
        log.info("getExpire 结果 {}", expire);
        exists = redisService.exists("test:testExists");
        log.info("test:testExists 存在状态: {}", exists);
    }
}
