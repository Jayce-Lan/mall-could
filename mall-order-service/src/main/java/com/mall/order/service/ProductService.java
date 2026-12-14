package com.mall.order.service;

import com.mall.order.common.PageResult;
import com.mall.order.dto.ProductCreateRequest;
import com.mall.order.entity.ProductEntity;
import com.mall.order.vo.ProductVO;

import java.util.List;

public interface ProductService {
    ProductVO preview(ProductCreateRequest request);

    List<ProductVO> previewBatch(List<ProductCreateRequest> requestsList);

    ProductVO create(ProductCreateRequest request);

    List<ProductVO> create(List<ProductCreateRequest> requests);

    ProductVO getById(Long id);

    PageResult<ProductVO> page(String name, Integer pageNum, Integer pageSize);

    PageResult<ProductVO> page2(String param, Integer pageNum, Integer pageSize);

    void update(Long id, ProductEntity request);

    void delete(Long id);

    void deductStock(Long productId, Integer quantity);

    void deductStockWithVersion(Long productId, Integer quantity);

    void deductStockWithPessimisticLock(Long productId, Integer quantity);
}
