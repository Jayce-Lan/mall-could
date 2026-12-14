package com.mall.order.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 负责数据库表与 Java 对象之间的映射
 */
@Data
public class ProductEntity {
    private Long id;

    private String name;

    private String category;

    private BigDecimal price;

    private Integer stock;

    private Integer version;

    private Integer status;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private BigDecimal minPrice;

    private BigDecimal maxPrice;
}
