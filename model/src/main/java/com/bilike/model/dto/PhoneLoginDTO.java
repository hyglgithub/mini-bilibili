package com.bilike.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 手机号登录请求参数。
 */
@Data
public class PhoneLoginDTO implements Serializable {

    /**
     * 手机
     */
    private String phoneNumber;
    /**
     * 响应错误码
     */
    private String code;
}
