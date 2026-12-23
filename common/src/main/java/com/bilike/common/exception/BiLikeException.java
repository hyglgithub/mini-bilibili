package com.bilike.common.exception;

/**
 * 业务异常，携带错误码与提示信息。
 */
public class BiLikeException extends RuntimeException {

    /**
     * 错误消息内容
     */
    private final String errMessage;

    /**
     * 根据错误提示信息构造业务异常。
     *
     * @param errMessage 错误提示信息
     */
    public BiLikeException(String errMessage) {
        super(errMessage);
        this.errMessage = errMessage;
    }

    /**
     * 获取错误提示信息。
     *
     * @return 错误提示信息
     */
    public String getErrMessage() {
        return errMessage;
    }

    /**
     * 将缓存对象转换为指定类型。
     *
     * @param commonError 错误
     */
    public static void cast(CommonError commonError) {
        throw new BiLikeException(commonError.getErrMessage());
    }

    /**
     * 将缓存对象转换为指定类型。
     *
     * @param errMessage 消息
     */
    public static void cast(String errMessage) {
        throw new BiLikeException(errMessage);
    }
}
