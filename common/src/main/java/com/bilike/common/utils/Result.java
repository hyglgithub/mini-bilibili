package com.bilike.common.utils;

import lombok.Getter;

/**
 * 统一响应体：仅输出 code / msg / data，不可变。
 */
@Getter
public final class Result {
    /**
     * 响应错误码
     */
    private final long code;
    /**
     * 响应提示信息
     */
    private final String msg;
    /**
     * 响应数据
     */
    private final Object data;

    /**
     * 根据错误码、提示信息与数据构造统一响应。
     *
     * @param code 响应错误码
     * @param msg 响应提示信息
     * @param data 响应数据
     */
    private Result(long code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /**
     * 根据错误码与提示信息构造统一响应。
     *
     * @param code 错误码
     * @param msg 提示信息
     * @param data 响应数据
     * @return 统一响应结果
     */
    private static Result of(IErrorCode code, String msg, Object data) {
        return new Result(code.getCode(), msg != null ? msg : code.getMessage(), data);
    }

    /**
     * 构造成功响应。
     *
     * @return 统一成功响应
     */
    public static Result ok() {
        return of(ResultCode.SUCCESS, null, null);
    }

    /**
     * 构造成功响应。
     *
     * @param data 响应数据
     * @return 统一成功响应
     */
    public static Result ok(Object data) {
        return of(ResultCode.SUCCESS, null, data);
    }

    /**
     * 构造成功响应。
     *
     * @param msg 提示信息
     * @return 统一成功响应
     */
    public static Result ok(String msg) {
        return of(ResultCode.SUCCESS, msg, null);
    }

    /**
     * 构造成功响应。
     *
     * @param data 响应数据
     * @param msg 提示信息
     * @return 统一成功响应
     */
    public static Result ok(Object data, String msg) {
        return of(ResultCode.SUCCESS, msg, data);
    }

    /**
     * 构造失败响应。
     *
     * @param errorCode 错误码
     * @return 统一失败响应
     */
    public static Result failed(IErrorCode errorCode) {
        return of(errorCode, null, null);
    }

    /**
     * 构造失败响应。
     *
     * @param errorCode 错误码
     * @param msg 提示信息
     * @return 统一失败响应
     */
    public static Result failed(IErrorCode errorCode, String msg) {
        return of(errorCode, msg, null);
    }

    /**
     * 构造失败响应。
     *
     * @param msg 提示信息
     * @return 统一失败响应
     */
    public static Result failed(String msg) {
        return of(ResultCode.FAILED, msg, null);
    }

    /**
     * 构造失败响应。
     *
     * @return 统一失败响应
     */
    public static Result failed() {
        return failed(ResultCode.FAILED);
    }

    /**
     * 构造参数校验失败响应。
     *
     * @return 统一校验失败响应
     */
    public static Result validateFailed() {
        return failed(ResultCode.VALIDATE_FAILED);
    }

    /**
     * 构造参数校验失败响应。
     *
     * @param msg 提示信息
     * @return 统一校验失败响应
     */
    public static Result validateFailed(String msg) {
        return of(ResultCode.VALIDATE_FAILED, msg, null);
    }

    /**
     * 构造未认证响应。
     *
     * @param msg 提示信息
     * @return 未认证响应
     */
    public static Result unauthorized(String msg) {
        return of(ResultCode.UNAUTHORIZED, msg, null);
    }

    /**
     * 构造无权限访问响应。
     *
     * @param msg 提示信息
     * @return 无权限响应
     */
    public static Result forbidden(String msg) {
        return of(ResultCode.FORBIDDEN, msg, null);
    }
}
