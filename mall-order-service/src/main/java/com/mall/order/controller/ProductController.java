package com.mall.order.controller;

import com.mall.order.common.ApiResponse;
import com.mall.order.common.PageResult;
import com.mall.order.dto.ProductCreateRequest;
import com.mall.order.entity.ProductEntity;
import com.mall.order.service.ProductService;
import com.mall.order.vo.ProductVO;
import org.springframework.web.bind.annotation.*;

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

    /**
     * 商品预览
     * @param request 录入商品
     * @return 返回商品
     */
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

    /**
     * 创建商品
     * @param request 商品信息
     * @return 返回结果
     */
    @PostMapping("/create")
    public ApiResponse<ProductVO> create(@Valid @RequestBody ProductCreateRequest request) {
        return ApiResponse.success("商品新增成功！", productService.create(request));
    }

    /**
     * 根据商品id获取商品
     * @param id 商品id
     * @return 返回结果
     */
    @GetMapping("/getById/{id}")
    public ApiResponse<ProductVO> getById(@PathVariable Long id) {
        return ApiResponse.success(productService.getById(id));
    }

    /**
     * 分页查询
     * @param name 商品名称
     * @param pageNum 页数
     * @param pageSize 每页长度
     * @return 返回分页结果
     */
    @PostMapping("/queryByPage")
    public ApiResponse<PageResult<ProductVO>> queryByPage(@RequestParam(required = false) String name,
                                                          @RequestParam(defaultValue = "1") Integer pageNum,
                                                          @RequestParam(defaultValue = "10") Integer pageSize) {
        return ApiResponse.success(productService.page(name, pageNum, pageSize));
    }

    @PostMapping("/updateById")
    public ApiResponse<Void> updateById(@RequestBody ProductEntity request) {
        productService.update(request.getId(), request);
        return ApiResponse.success("商品修改成功！", null);
    }

    @DeleteMapping("/deleteById/{id}")
    public ApiResponse<Void> deleteById(@PathVariable Long id) {
        productService.delete(id);
        return ApiResponse.success("商品删除成功！", null);
    }

    /**
     * 修改商品库存
     * @param request 只抓取商品的id、库存
     * @return 返回结果
     */
    @PostMapping("/updateStockById")
    public ApiResponse<Void> updateStockById(@RequestBody ProductEntity request) {
        ProductEntity entity = new ProductEntity();
        entity.setId(request.getId());
        entity.setStock(request.getStock());
        productService.update(request.getId(), entity);
        return ApiResponse.success("商品库存修改成功!", null);
    }
}
