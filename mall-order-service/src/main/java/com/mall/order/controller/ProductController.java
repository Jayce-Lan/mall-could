package com.mall.order.controller;

import com.mall.order.common.ApiResponse;
import com.mall.order.common.PageResult;
import com.mall.order.dto.ProductCreateRequest;
import com.mall.order.dto.StockDeductRequest;
import com.mall.order.entity.ProductEntity;
import com.mall.order.service.ProductCacheService;
import com.mall.order.service.ProductService;
import com.mall.order.vo.ProductVO;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    private final ProductCacheService productCacheService;

//    public ProductController(ProductService productService) {
//        this.productService = productService;
//    }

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
     * 批量添加商品
     * @param requests
     * @return
     */
    @PostMapping("/createList")
    public ApiResponse<List<ProductVO>> createList(@Valid @RequestBody List<ProductCreateRequest> requests) {
        return ApiResponse.success("商品新增成功！", productService.create(requests));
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

    /**
     * 分页查询
     * @param param 用户传入的条件，json存储，转为字符串传入
     * @param pageNum 页数
     * @param pageSize 每页长度
     * @return 返回分页结果
     */
    @PostMapping("/queryByPage2")
    public ApiResponse<PageResult<ProductVO>> queryByPage2(@RequestParam(required = false) String param,
                                                          @RequestParam(defaultValue = "1") Integer pageNum,
                                                          @RequestParam(defaultValue = "10") Integer pageSize) {
        return ApiResponse.success(productService.page2(param, pageNum, pageSize));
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

    /**
     * 修改商品上架状态
     * @param request 只抓取id、上架状态
     * @return 返回结果
     */
    @PostMapping("/updateStatusById")
    public ApiResponse<Void> updateStatusById(@RequestBody ProductEntity request) {
        ProductEntity entity = new ProductEntity();
        entity.setId(request.getId());
        entity.setStatus(request.getStatus());
        productService.update(request.getId(), entity);
        return ApiResponse.success("商品"
                + (entity.getStatus() == 1 ? "上架" : "下架")
                + "成功!", null);
    }

    /**
     * MySQL原子化
     * @param request
     * @return
     */
    @PostMapping("/deductStock")
    public ApiResponse<Void> deductStock(@Valid @RequestBody StockDeductRequest request) {
        productService.deductStock(request.getProductId(), request.getQuantity());
        return ApiResponse.success("库存扣减成功！", null);
    }

    /**
     * 乐观锁扣减库存
     * @param request
     * @return
     */
    @PostMapping("/deductStockWithVersion")
    public ApiResponse<Void> deductStockWithVersion(@Valid @RequestBody StockDeductRequest request) {
        productService.deductStockWithVersion(request.getProductId(), request.getQuantity());
        return ApiResponse.success("库存扣减成功！", null);
    }

    @PostMapping("/cache/queryById")
    public ApiResponse<ProductEntity> queryCacheById(@RequestParam Long productId) {
        return ApiResponse.success(productCacheService.getProductById(productId));
    }

    @PostMapping("/cache/queryById2")
    public ApiResponse<ProductEntity> queryCacheByIdWithMutex(@RequestParam Long productId) {
        return ApiResponse.success(productCacheService.getProductWithMutex(productId));
    }
}
