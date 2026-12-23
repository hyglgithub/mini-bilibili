package com.bilike.common.exception;

public class BiLikeException extends RuntimeException {

    private final String errMessage;

    public BiLikeException(String errMessage) {
        super(errMessage);
        this.errMessage = errMessage;
    }

    public String getErrMessage() {
        return errMessage;
    }

    public static void cast(CommonError commonError) {
        throw new BiLikeException(commonError.getErrMessage());
    }

    public static void cast(String errMessage) {
        throw new BiLikeException(errMessage);
    }
}
