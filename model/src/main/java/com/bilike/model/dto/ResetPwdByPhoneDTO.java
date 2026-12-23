package com.bilike.model.dto;

import lombok.Data;

/**
 * 手机号重置密码请求参数。
 */
@Data
public class ResetPwdByPhoneDTO {

    private String newPwd;
    private String confirmPwd;
    private String phone;
    private String code;
}
