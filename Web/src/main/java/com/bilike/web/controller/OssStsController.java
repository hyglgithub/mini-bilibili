package com.bilike.web.controller;

import com.bilike.common.utils.Result;
import com.bilike.common.utils.UserDTOHolder;
import com.bilike.model.dto.GetOssStsParam;
import com.bilike.web.service.OssStsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotBlank;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sts")
@Tag(name = "本地对象存储上传授权接口(MinIO)")
@Validated
public class OssStsController {

    @Resource
    OssStsService ossStsService;

    @GetMapping("/image")
    @Operation(summary = "获取图片上传预签名地址 " +
            "type: avatar-头像 background-背景图 dynamicImage-动态图片 chatImage-聊天图片 commentImage-评论图片其中之一")
    public Result getOssStsImage(@ParameterObject @Validated GetOssStsParam getOssStsParam) {
        Long userId = UserDTOHolder.getUserDTO().getId();
        return ossStsService.getOssStsImage(userId, getOssStsParam);
    }

    @GetMapping("/video")
    @Operation(summary = "获取视频上传预签名地址")
    public Result getOssStsVideo(@NotBlank @RequestParam String suffix) {
        Long userId = UserDTOHolder.getUserDTO().getId();
        return ossStsService.getOssStsVideo(userId, suffix);
    }
}
