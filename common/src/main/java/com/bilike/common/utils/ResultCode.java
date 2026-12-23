package com.bilike.common.utils;

import lombok.Getter;

/**
 * 统一响应状态码枚举。
 */
@Getter
public enum ResultCode implements IErrorCode {
    SUCCESS(200, "操作成功"),
    FAILED(500, "操作失败"),
    VALIDATE_FAILED(404, "参数检验失败"),
    UNAUTHORIZED(401, "暂未登录或token已经过期"),
    FORBIDDEN(403, "没有相关权限");
    /**
     * 响应错误码
     */
    private long code;
    /**
     * 错误消息内容
     */
    private String message;

    /**
     * 根据错误码与描述构造结果码枚举。
     *
     * @param code 响应错误码
     * @param message 错误消息内容
     */
    private ResultCode(long code, String message) {
        this.code = code;
        this.message = message;
    }

}
