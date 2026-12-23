package com.bilike.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 获取 OSS 临时上传凭证的请求参数。
 */
@Data
@Schema(description = "获取OSS图片上传临时授权参数")
public class GetOssStsParamDTO {

    /**
     * 文件后缀名
     */
    @Schema(description = "上传后缀名")
    @NotBlank(message = "上传后缀名不能为空")
    private String suffix;

    /**
     * 类型
     */
    @Schema(description = "上传类型")
    @NotBlank(message = "上传类型不能为空")
    private String type;
}
