package com.mall.order.service.impl;

import com.alibaba.fastjson2.JSON;
import com.mall.order.common.CommonDict;
import com.mall.order.entity.ProductEntity;
import com.mall.order.mapper.ProductMapper;
import com.mall.order.service.ProductCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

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

    private static final long CACHE_TIMEOUT = 30;

    @Override
    public ProductEntity getProductById(Long productId) {
        String key = CommonDict.PRODUCT_KEY_PREFIX + productId;
        // 1. 查询Redis
        String cacheValue = redisTemplate.opsForValue().get(key);

        // 2. 缓存命中
        if (cacheValue != null) {
            log.info("缓存命中，命中结果: {}", cacheValue);
            return JSON.parseObject(cacheValue, ProductEntity.class);
        }

        // 3. 查询mysql
        ProductEntity product = productMapper.selectById(productId);
        if (product == null) {
            return null;
        }

        // 4. 写入redis
        redisTemplate.opsForValue().set(key, JSON.toJSONString(product), CACHE_TIMEOUT, TimeUnit.MINUTES);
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
}
