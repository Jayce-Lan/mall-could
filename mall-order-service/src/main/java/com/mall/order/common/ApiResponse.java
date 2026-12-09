package com.mall.order.common;

import lombok.Data;

/**
 * 统一返回值
 */

@Data
public class ApiResponse<T> {
    private int code;

    private String message;

    private T data;

    public ApiResponse() {
    }

    public ApiResponse(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(0, "success", data);
    }

    public static <T> ApiResponse<T> success(
            String message, T data) {

        return new ApiResponse<>(0, message, data);
    }

    public static <T> ApiResponse<T> failure(
            int code, String message) {

        return new ApiResponse<>(code, message, null);
    }
}
