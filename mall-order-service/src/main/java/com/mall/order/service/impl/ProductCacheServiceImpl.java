package com.mall.order.service.impl;

import com.alibaba.fastjson2.JSON;
import com.mall.order.common.CommonDict;
import com.mall.order.entity.ProductEntity;
import com.mall.order.mapper.ProductMapper;
import com.mall.order.service.ProductCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 商品缓存实现
 */
@Service
@Log4j2
@RequiredArgsConstructor
public class ProductCacheServiceImpl implements ProductCacheService {
    private final StringRedisTemplate redisTemplate;

    private final ProductMapper productMapper;

    /**
     * 释放锁脚本
     */
    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT;

    static {
        UNLOCK_SCRIPT = new DefaultRedisScript<>();
        UNLOCK_SCRIPT.setScriptText(
                "if redis.call('get', KEYS[1]) == ARGV[1] then " +
                        "return redis.call('del', KEYS[1]) " +
                        "else return 0 end"
        );
        UNLOCK_SCRIPT.setResultType(Long.class);
    }

    @Override
    public ProductEntity getProductById(Long productId) {
        String key = CommonDict.PRODUCT_KEY_PREFIX + productId;
        // 1. 查询Redis
        String cacheValue = redisTemplate.opsForValue().get(key);

        // 2. 缓存命中
        if (cacheValue != null) {
            log.info("缓存命中，命中结果: {}", cacheValue);
            // 2.1 判断是否为空对象
            if (CommonDict.NULL_VALUE.equals(cacheValue)) {
                log.info("商品不存在，命中空对象...");
                return null;
            }
            return JSON.parseObject(cacheValue, ProductEntity.class);
        }

        // 3. 查询mysql
        ProductEntity product = productMapper.selectById(productId);
        if (product == null) {
            // 3.1 商品不存在，缓存空对象，防止缓存穿透
            redisTemplate.opsForValue().set(key,
                    CommonDict.NULL_VALUE,
                    CommonDict.CACHE_TIMEOUT_60,
                    TimeUnit.SECONDS);
            log.info("查询商品不存在，写入空缓存...");
            return null;
        }

        // 4. 写入redis
        redisTemplate.opsForValue().set(key,
                JSON.toJSONString(product),
                CommonDict.CACHE_TIMEOUT_30,
                TimeUnit.MINUTES);
        // 5. 返回商品
        return product;
    }

    @Override
    public void deleteProductCache(Long productId) {
        String key = CommonDict.PRODUCT_KEY_PREFIX + productId;
        Boolean delete = redisTemplate.delete(key);
        if (delete) {
            log.info("key 为 {} 的值删除成功...", key);
        } else {
            log.warn("key 为 {} 的值删除失败...", key);
        }
    }

    /**
     * 释放锁的查询方法
     * 互斥锁，防止缓存击穿
     * @param productId
     * @return
     */
    @Override
    public ProductEntity getProductWithMutex(Long productId) {
        String key = CommonDict.PRODUCT_KEY_PREFIX + productId;
        // 1. 第一次查询缓存
        String cacheValue = redisTemplate.opsForValue().get(key);

        if (cacheValue != null) {
            log.warn("获取商品成功...", cacheValue);
            if (CommonDict.NULL_VALUE.equals(cacheValue)) {
                return null;
            }
            return JSON.parseObject(cacheValue, ProductEntity.class);
        }

        // 2. 缓存不存在，尝试获取互斥锁
        String lockKey = CommonDict.PRODUCT_KEY_PREFIX_LOCK + productId;
        String lockValue = UUID.randomUUID().toString();

        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey,
                lockValue,
                CommonDict.CACHE_TIMEOUT_10,
                TimeUnit.SECONDS);

        // 3. 获取锁成功
        if (Boolean.TRUE.equals(locked)) {
            try {
                // 4. 第二次查询缓存
                cacheValue = redisTemplate.opsForValue().get(key);
                if (cacheValue != null) {
                    log.warn("获取商品成功...", cacheValue);
                    if (CommonDict.NULL_VALUE.equals(cacheValue)) {
                        return null;
                    }
                    return JSON.parseObject(cacheValue, ProductEntity.class);
                }

                // 5. 查询MySQL
                ProductEntity product = productMapper.selectById(productId);
                if (product == null) {
                    redisTemplate.opsForValue().set(key,
                            CommonDict.NULL_VALUE,
                            CommonDict.CACHE_TIMEOUT_60,
                            TimeUnit.SECONDS);
                    return null;
                }

                log.warn("获取商品成功...", JSON.toJSONString(product));

                // 6. 重建缓存
                redisTemplate.opsForValue().set(key,
                        JSON.toJSONString(product),
                        CommonDict.CACHE_TIMEOUT_30,
                        TimeUnit.MINUTES);
                return product;
            } finally {
                // 7. 释放锁
                redisTemplate.execute(
                        UNLOCK_SCRIPT,
                        Collections.singletonList(lockKey),
                        lockValue
                );
            }
        }
        // 8. 没有获取到锁，短暂等待后重试查询缓存（重试20次，每次等待50秒）
        for (int i = 0; i < 20; i++) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalArgumentException("等待商品缓存重建时被中断...", e);
            }
            cacheValue = redisTemplate.opsForValue().get(key);
            if (cacheValue != null) {
                log.warn("获取商品成功...", cacheValue);
                if (CommonDict.NULL_VALUE.equals(cacheValue)) {
                    return null;
                }
                return JSON.parseObject(cacheValue, ProductEntity.class);
            }
        }
        throw new IllegalArgumentException("商品缓存正在重建，稍后重试！");
    }
}
