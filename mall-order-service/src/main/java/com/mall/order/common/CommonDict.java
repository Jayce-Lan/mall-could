package com.mall.order.common;

public class CommonDict {
    /**
     * Redis用于写表的key
     */
    public static final String PRODUCT_KEY_PREFIX = "mall:product:";
    /**
     * 互斥锁
     */
    public static final String PRODUCT_KEY_PREFIX_LOCK = "mall:lock:product:";
    /**
     * 约定一个特殊值，表示数据库中不存在该商品
     */
    public static final String NULL_VALUE = "__NULL__";

    /**
     * 超时时间
     */
    public static final long CACHE_TIMEOUT_10 = 10;
    public static final long CACHE_TIMEOUT_30 = 30;
    public static final long CACHE_TIMEOUT_60 = 60;
}
