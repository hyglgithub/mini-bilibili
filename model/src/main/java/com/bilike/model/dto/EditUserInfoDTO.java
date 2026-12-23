package com.bilike.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 修改用户资料请求参数。
 */
@Data
public class EditUserInfoDTO {

    /**
     * 名称
     */
    @Schema(description = "用户昵称")
    private String nickName;

    /**
     * 头像
     */
    @Schema(description = "用户头像")
    private String avatar;

    /**
     * 简介
     */
    @Schema(description = "用户签名")
    private String intro;

    /**
     * 生日
     */
    @Schema(description = "出生日期")
    private LocalDateTime birthday;

    /**
     * bj封面
     */
    @Schema(description = "个人中心背景图")
    private String bjCover;
}
