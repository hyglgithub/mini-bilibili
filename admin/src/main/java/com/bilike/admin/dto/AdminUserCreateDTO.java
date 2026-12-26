package com.bilike.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 管理端新增用户参数。
 */
@Data
public class AdminUserCreateDTO {

    /**
     * 登录用户名
     */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 64, message = "用户名长度需在 3 到 64 之间")
    private String userName;

    /**
     * 初始密码
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 64, message = "密码长度需在 6 到 64 之间")
    private String password;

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

    /**
     * 分配的角色主键列表
     */
    private List<Long> roleIds;
}
