package com.bilike.admin.vo;

import lombok.Data;

/**
 * 管理端角色展示对象。
 */
@Data
public class AdminRoleVO {

    /**
     * 角色主键
     */
    private Long id;

    /**
     * 角色名称
     */
    private String name;

    /**
     * 角色标识
     */
    private String roleKey;

    /**
     * 状态：0正常、1停用
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 已授权菜单数量
     */
    private Integer menuCount;

    /**
     * 创建时间
     */
    private String createTime;
}
