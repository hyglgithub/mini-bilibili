package com.bilike.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 手机号登录请求参数。
 */
@Data
public class PhoneLoginDTO implements Serializable {

    private String phoneNumber;
    private String code;
}
