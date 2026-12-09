package com.mall.order.dto;

import lombok.Data;

import javax.validation.constraints.*;
import java.math.BigDecimal;

/**
 * @NotNull	不能为 null
 * @NotBlank 字符串不能为 null、空字符串或纯空格
 * @Size 限制长度或集合大小
 * @Min 最小整数值
 * @DecimalMin 最小十进制值
 * @Digits 限制整数位数和小数位数
 */

@Data
public class ProductCreateRequest {
    @NotBlank(message = "商品名称name不能为空")
    @Size(max = 100, message = "商品名称不能超过100个字符")
    private String name;

    @NotNull(message = "商品价格price不能为空")
    @DecimalMin(value = "0.01", message = "商品价格必须大于0")
    @Digits(
            integer = 10,
            fraction = 2,
            message = "商品价格最多支持10位整数和2位小数"
    )
    private BigDecimal price;

    @NotNull(message = "库存stock不能为空")
    @Min(value = 0, message = "库存不能小于0")
    private Integer stock;

    @NotNull(message = "商品分类category不能为空")
    @Size(max = 50, message = "商品分类不能超过50个字符")
    private String category;
}
