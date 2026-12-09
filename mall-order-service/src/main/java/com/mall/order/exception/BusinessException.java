package com.mall.order.exception;

import lombok.Getter;

/**
 * 统一异常处理
 */
@Getter
public class BusinessException extends RuntimeException {
    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
