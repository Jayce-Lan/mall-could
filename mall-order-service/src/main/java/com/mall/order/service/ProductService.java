package com.mall.order.service;

import com.mall.order.dto.ProductCreateRequest;
import com.mall.order.vo.ProductVO;

import java.util.List;

public interface ProductService {
    ProductVO preview(ProductCreateRequest request);
    List<ProductVO> previewBatch(List<ProductCreateRequest> requestsList);
}
