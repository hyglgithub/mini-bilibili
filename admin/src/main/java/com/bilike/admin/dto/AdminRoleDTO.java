package com.bilike.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理端角色新增与编辑参数。
 */
@Data
public class AdminRoleDTO {

    /**
     * 角色名称
     */
    @NotBlank(message = "角色名称不能为空")
    @Size(max = 64, message = "角色名称不能超过 64 字")
    private String name;

    /**
     * 角色标识，如 editor
     */
    @NotBlank(message = "角色标识不能为空")
    @Pattern(regexp = "[a-zA-Z][a-zA-Z0-9_-]{1,63}", message = "角色标识需以字母开头，仅含字母数字下划线或连字符")
    private String roleKey;

    /**
     * 状态：0正常、1停用
     */
    @NotBlank(message = "角色状态不能为空")
    @Pattern(regexp = "[01]", message = "角色状态只能为 0 或 1")
    private String status;

    /**
     * 备注
     */
    @Size(max = 255, message = "备注不能超过 255 字")
    private String remark;
}
