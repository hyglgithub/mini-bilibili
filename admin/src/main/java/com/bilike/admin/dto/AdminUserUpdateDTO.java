package com.bilike.admin.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理端更新用户资料参数。
 */
@Data
public class AdminUserUpdateDTO {

    /**
     * 昵称
     */
    @Size(max = 64, message = "昵称不能超过 64 字")
    private String nickName;

    /**
     * 邮箱
     */
    @Size(max = 128, message = "邮箱不能超过 128 字")
    private String email;

    /**
     * 手机号
     */
    @Size(max = 32, message = "手机号不能超过 32 字")
    private String phoneNumber;
}
