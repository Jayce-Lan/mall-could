package com.mall.order.service;

import com.mall.order.entity.ProductEntity;

public interface ProductCacheService {
    ProductEntity getProductById(Long productId);
    void deleteProductCache(Long productId);
    ProductEntity getProductWithMutex(Long productId);
}
