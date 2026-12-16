package com.mall.order.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 并发请求DTO
 */
@Data
public class StockConcurrencyRequest {
    @NotNull(message = "商品ID不能为空")
    private Long productId;

    @NotNull(message = "并发请求数量不能为空")
    @Min(value = 1, message = "并发请求数量至少为1")
    private Integer requestCount;

    @NotNull(message = "每次扣减数量不能为空")
    @Min(value = 1, message = "每次扣减数量至少为1")
    private Integer quantity;
}
