package com.mall.order.vo;

import lombok.Data;

/**
 * 并发返回对象
 */
@Data
public class StockConcurrencyVO {
    /**
     * 提交的并发任务数量
     */
    private Integer requestCount;

    /**
     * 扣减成功数量
     */
    private Integer successCount;

    /**
     * 扣减失败数量
     */
    private Integer failCount;

    /**
     * 初始库存
     */
    private Integer initialStock;

    /**
     * 最终库存
     */
    private Integer finalStock;

    /**
     * 根据成功扣减次数计算的预期库存
     */
    private Integer expectedStock;
}
