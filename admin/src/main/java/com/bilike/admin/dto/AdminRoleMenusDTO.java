package com.bilike.admin.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 管理端角色菜单授权参数。
 */
@Data
public class AdminRoleMenusDTO {

    /**
     * 菜单主键列表，空列表表示清空授权
     */
    @NotNull(message = "菜单列表不能为空")
    private List<Long> menuIds;
}
