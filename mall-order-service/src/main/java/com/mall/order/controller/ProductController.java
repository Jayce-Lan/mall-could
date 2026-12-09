package com.mall.order.controller;

import com.mall.order.common.ApiResponse;
import com.mall.order.dto.ProductCreateRequest;
import com.mall.order.service.ProductService;
import com.mall.order.vo.ProductVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * @RestController REST 控制器
 * @RequestMapping 设置统一请求路径
 * @PostMapping 映射 POST 请求
 * @RequestBody JSON 转 Java 对象
 * @Valid 触发参数校验
 */

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping("/preview")
    public ApiResponse<ProductVO> preview(@Valid @RequestBody ProductCreateRequest request) {
        ProductVO preview = productService.preview(request);
        return ApiResponse.success(preview);
    }

    /**
     * 批量请求
     * @param requestList 批量请求内容
     * @return 返回内容
     */
    @PostMapping("/preview/batch")
    public ApiResponse<List<ProductVO>> previewBatch(@Valid @RequestBody List<ProductCreateRequest> requestList) {
        List<ProductVO> productVOS = productService.previewBatch(requestList);
        return ApiResponse.success(productVOS);
    }
}
