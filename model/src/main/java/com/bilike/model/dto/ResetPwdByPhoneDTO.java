package com.bilike.model.dto;

import lombok.Data;

/**
 * 手机号重置密码请求参数。
 */
@Data
public class ResetPwdByPhoneDTO {

    /**
     * 新密码
     */
    private String newPwd;
    /**
     * 确认密码
     */
    private String confirmPwd;
    /**
     * 手机号
     */
    private String phone;
    /**
     * 响应错误码
     */
    private String code;
}
