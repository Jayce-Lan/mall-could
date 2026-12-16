package com.mall.order.controller;

import com.mall.order.common.ApiResponse;
import com.mall.order.dto.StockConcurrencyRequest;
import com.mall.order.service.StockConcurrencyService;
import com.mall.order.vo.StockConcurrencyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/products")
@Validated
public class StockConcurrencyController {
    @Autowired
    private StockConcurrencyService stockConcurrencyService;

    @PostMapping("/concurrencyTest")
    public ApiResponse<StockConcurrencyVO> concurrencyTest(@Valid @RequestBody StockConcurrencyRequest request) {
        return ApiResponse.success(stockConcurrencyService.testConcurrentDeduct(request));
    }
}
