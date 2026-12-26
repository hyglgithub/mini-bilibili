package com.bilike.admin.vo;

import lombok.Data;

/**
 * 用户与角色关联展示对象。
 */
@Data
public class AdminUserRoleVO {

    /**
     * 用户主键
     */
    private Long userId;

    /**
     * 角色主键
     */
    private Long roleId;

    /**
     * 角色名称
     */
    private String roleName;
}
