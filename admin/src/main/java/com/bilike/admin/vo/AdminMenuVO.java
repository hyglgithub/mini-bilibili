package com.bilike.admin.vo;

import lombok.Data;

/**
 * 管理端权限菜单展示对象。
 */
@Data
public class AdminMenuVO {

    /**
     * 菜单主键
     */
    private Long id;

    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 路由路径
     */
    private String path;

    /**
     * 前端组件
     */
    private String component;

    /**
     * 是否可见：0显示、1隐藏
     */
    private String visible;

    /**
     * 状态：0正常、1停用
     */
    private String status;

    /**
     * 权限标识，如 video:list
     */
    private String perms;

    /**
     * 图标
     */
    private String icon;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private String createTime;
}
