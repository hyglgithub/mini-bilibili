package com.bilike.model.dto;

import lombok.Data;

/**
 * 用户基础信息数据传输对象。
 */
@Data
public class UserDTO {
    private Long id;
    private String userName;
    private String nickName;
    private String avatar;
    private String password;
}
