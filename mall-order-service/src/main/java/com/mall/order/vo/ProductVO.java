package com.mall.order.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 组织返回给客户端的数据
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductVO {
    private String name;

    private BigDecimal price;

    private Integer stock;

    private String category;

    private Long id;

    private Integer status;

    private LocalDateTime createTime;
}
