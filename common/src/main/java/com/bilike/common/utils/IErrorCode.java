package com.bilike.common.utils;

/**
 * API返回码接口。
 */
public interface IErrorCode {
    /**
     * 获取验证码。
     *
     * @return 数值结果
     */
    long getCode();

    /**
     * 获取异常提示信息。
     *
     * @return 字符串结果
     */
    String getMessage();
}
