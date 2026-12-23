package com.bilike.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * 媒资文件分页查询条件。
 */
@Data
@ToString
public class QueryMediaParamsDTO {

    /**
     * 文件名称
     */
    @Schema(description = "媒资文件名称")
    private String fileName;

    /**
     * 文件
     */
    @Schema(description = "媒资类型")
    private String fileType;

    /**
     * 状态
     */
    @Schema(description = "审核状态")
    private String auditStatus;
}
