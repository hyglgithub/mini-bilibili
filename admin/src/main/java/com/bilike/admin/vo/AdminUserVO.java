package com.bilike.admin.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 管理端用户列表展示对象。
 */
@Data
public class AdminUserVO {

    /**
     * 用户主键
     */
    private Long id;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 昵称
     */
    private String nickName;

    /**
     * 账号状态：0正常、1停用
     */
    private String status;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String phoneNumber;

    /**
     * 用户类型：0管理员、1普通用户
     */
    private String userType;

    /**
     * 注册时间
     */
    private String createTime;

    /**
     * 已分配的角色主键列表
     */
    private List<Long> roleIds = new ArrayList<>();

    /**
     * 已分配的角色名称列表
     */
    private List<String> roleNames = new ArrayList<>();
}
