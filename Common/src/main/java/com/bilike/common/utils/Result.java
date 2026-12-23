package com.bilike.common.utils;

import lombok.Getter;

/**
 * 统一响应体：仅输出 code / msg / data，不可变。
 */
@Getter
public final class Result {
    private final long code;
    private final String msg;
    private final Object data;

    private Result(long code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    private static Result of(IErrorCode code, String msg, Object data) {
        return new Result(code.getCode(), msg != null ? msg : code.getMessage(), data);
    }

    public static Result ok() {
        return of(ResultCode.SUCCESS, null, null);
    }

    public static Result ok(Object data) {
        return of(ResultCode.SUCCESS, null, data);
    }

    public static Result ok(String msg) {
        return of(ResultCode.SUCCESS, msg, null);
    }

    public static Result ok(Object data, String msg) {
        return of(ResultCode.SUCCESS, msg, data);
    }

    public static Result failed(IErrorCode errorCode) {
        return of(errorCode, null, null);
    }

    public static Result failed(IErrorCode errorCode, String msg) {
        return of(errorCode, msg, null);
    }

    public static Result failed(String msg) {
        return of(ResultCode.FAILED, msg, null);
    }

    public static Result failed() {
        return failed(ResultCode.FAILED);
    }

    public static Result validateFailed() {
        return failed(ResultCode.VALIDATE_FAILED);
    }

    public static Result validateFailed(String msg) {
        return of(ResultCode.VALIDATE_FAILED, msg, null);
    }

    public static Result unauthorized(String msg) {
        return of(ResultCode.UNAUTHORIZED, msg, null);
    }

    public static Result forbidden(String msg) {
        return of(ResultCode.FORBIDDEN, msg, null);
    }
}
