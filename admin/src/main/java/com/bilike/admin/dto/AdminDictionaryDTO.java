package com.bilike.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理端字典维护参数。
 */
@Data
public class AdminDictionaryDTO {

    /**
     * 字典名称。
     */
    @NotBlank(message = "字典名称不能为空")
    @Size(max = 64, message = "字典名称不能超过 64 个字符")
    private String name;
}
