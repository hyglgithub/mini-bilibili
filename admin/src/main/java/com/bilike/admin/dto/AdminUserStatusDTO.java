package com.bilike.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 管理端用户启停参数。
 */
@Data
public class AdminUserStatusDTO {

    /**
     * 账号状态：0正常、1停用。
     */
    @NotBlank(message = "账号状态不能为空")
    @Pattern(regexp = "[01]", message = "账号状态只能为 0 或 1")
    private String status;
}
