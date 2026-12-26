package com.bilike.admin.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 管理端用户角色分配参数。
 */
@Data
public class AdminUserRolesDTO {

    /**
     * 角色主键列表，空列表表示清除全部角色
     */
    @NotNull(message = "角色列表不能为空")
    private List<Long> roleIds;
}
