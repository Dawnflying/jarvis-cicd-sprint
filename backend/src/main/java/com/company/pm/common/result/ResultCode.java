package com.company.pm.common.result;

import lombok.Getter;

/**
 * 响应码枚举
 */
@Getter
public enum ResultCode {
    
    /**
     * 成功
     */
    SUCCESS(0, "success"),
    
    /**
     * 失败
     */
    FAIL(1000, "操作失败"),
    
    /**
     * 参数错误
     */
    PARAM_ERROR(1001, "参数错误"),
    
    /**
     * 认证失败
     */
    AUTH_FAILED(2001, "认证失败"),
    
    /**
     * 权限不足
     */
    PERMISSION_DENIED(2002, "权限不足"),
    
    /**
     * Token过期
     */
    TOKEN_EXPIRED(2003, "Token已过期"),
    
    /**
     * Token无效
     */
    TOKEN_INVALID(2004, "Token无效"),
    
    /**
     * 业务逻辑错误
     */
    BUSINESS_ERROR(2000, "业务逻辑错误"),
    
    /**
     * 数据不存在
     */
    DATA_NOT_FOUND(3000, "数据不存在"),
    
    /**
     * 数据已存在
     */
    DATA_ALREADY_EXISTS(3001, "数据已存在"),
    
    /**
     * 状态不允许
     */
    STATUS_NOT_ALLOWED(3002, "状态不允许"),
    
    /**
     * 服务器错误
     */
    SERVER_ERROR(5000, "服务器错误");
    
    private final Integer code;
    private final String message;
    
    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}

