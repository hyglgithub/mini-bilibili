package com.bilike.model.dto;

import lombok.Data;

/**
 * 用户基础信息数据传输对象。
 */
@Data
public class UserDTO {
    /**
     * 主键 ID
     */
    private Long id;
    /**
     * 用户
     */
    private String userName;
    /**
     * 名称
     */
    private String nickName;
    /**
     * 头像
     */
    private String avatar;
    /**
     * 密码
     */
    private String password;
}
