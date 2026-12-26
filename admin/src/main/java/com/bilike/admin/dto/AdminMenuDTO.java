package com.bilike.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理端权限菜单新增与编辑参数。
 */
@Data
public class AdminMenuDTO {

    /**
     * 菜单名称
     */
    @NotBlank(message = "菜单名称不能为空")
    @Size(max = 64, message = "菜单名称不能超过 64 字")
    private String menuName;

    /**
     * 路由路径
     */
    @Size(max = 255, message = "路径不能超过 255 字")
    private String path;

    /**
     * 前端组件
     */
    @Size(max = 255, message = "组件不能超过 255 字")
    private String component;

    /**
     * 是否可见：0显示、1隐藏
     */
    @NotBlank(message = "可见性不能为空")
    @Pattern(regexp = "[01]", message = "可见性只能为 0 或 1")
    private String visible;

    /**
     * 状态：0正常、1停用
     */
    @NotBlank(message = "菜单状态不能为空")
    @Pattern(regexp = "[01]", message = "菜单状态只能为 0 或 1")
    private String status;

    /**
     * 权限标识，如 video:list
     */
    @Size(max = 128, message = "权限标识不能超过 128 字")
    private String perms;

    /**
     * 图标
     */
    @Size(max = 128, message = "图标不能超过 128 字")
    private String icon;

    /**
     * 备注
     */
    @Size(max = 255, message = "备注不能超过 255 字")
    private String remark;
}
