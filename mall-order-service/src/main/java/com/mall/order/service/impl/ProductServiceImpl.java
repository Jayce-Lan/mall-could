package com.mall.order.service.impl;

import com.alibaba.fastjson2.JSON;
import com.mall.order.dto.ProductCreateRequest;
import com.mall.order.service.ProductService;
import com.mall.order.vo.ProductVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {
    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

    @Override
    public ProductVO preview(ProductCreateRequest request) {
        log.info("商品预览 request - {}", JSON.toJSONString(request));

        ProductVO result = new ProductVO(request.getName(), request.getPrice(), request.getStock(), request.getCategory());

        log.info("商品生成成功 result - {}", JSON.toJSONString(result));

        return result;
    }

    @Override
    public List<ProductVO> previewBatch(List<ProductCreateRequest> requestsList) {
        log.info("商品预览 request - {}", JSON.toJSONString(requestsList));

        List<ProductVO> results = new ArrayList<>();

        requestsList.forEach(item -> {
            results.add(new ProductVO(item.getName(), item.getPrice(), item.getStock(), item.getCategory()));
        });

        log.info("商品生成成功 result - {}", JSON.toJSONString(results));
        return results;
    }
}
