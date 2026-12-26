package com.bilike.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理端视频状态审核参数。
 */
@Data
public class AdminVideoStatusDTO {

    /**
     * 视频状态：0待审核/下架、1已发布、2限流、3已删除。
     */
    @NotNull(message = "视频状态不能为空")
    @Min(value = 0, message = "视频状态不合法")
    @Max(value = 3, message = "视频状态不合法")
    private Integer statusId;
}
