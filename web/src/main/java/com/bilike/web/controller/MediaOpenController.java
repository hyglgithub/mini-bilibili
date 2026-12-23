package com.bilike.web.controller;

import cn.hutool.core.util.StrUtil;
import com.bilike.common.utils.MediaUtil;
import com.bilike.common.utils.Result;
import com.bilike.model.entity.MediaFiles;
import com.bilike.web.service.MediaFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 媒资文件开放访问接口控制器。
 */
@Slf4j
@RestController
@Validated
@RequestMapping("/api/v1/media/open")
@Tag(name = "媒资文件预览接口")
public class MediaOpenController {

    /**
     * 媒资文件服务
     */
    @Autowired
    private MediaFileService mediaFileService;

    /**
     * 注入的媒资工具
     */
    @Autowired
    private MediaUtil mediaUtil;

    /**
     * 预览文件。
     *
     * @param mediaId 媒资文件 ID
     * @return 视频播放地址
     */
    @Operation(summary = "预览文件")
    @GetMapping("/preview/{mediaId}")
    public Result getPlayUrlByMediaId(@PathVariable String mediaId) {
        // 查询媒资文件信息
        MediaFiles mediaFiles = mediaFileService.getFileById(mediaId);

        if (mediaFiles == null) {
            return Result.failed("找不到资源");
        }
        // 取出视频播放地址
        String url = mediaFiles.getUrl();
        if (StrUtil.isEmpty(url)) {
            return Result.failed("该资源暂不支持访问");
        }

        String totalUrl = mediaUtil.getTotalUrl(mediaFiles.getUrl());
        return Result.ok(totalUrl);
    }
}
