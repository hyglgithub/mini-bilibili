package com.bilike.web.controller;

import com.bilike.common.utils.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;

/**
 * 视频状态表 前端控制器。
 */
@RestController
@Validated
@RequestMapping("/api/v1/video-statuses")
@Tag(name = "视频状态接口")
public class VideoStatusController {

    /**
     * 视频状态列表（最小实现）。
     *
     * @return 统一响应结果
     */
    @GetMapping("/list")
    @Operation(summary = "视频状态列表（最小实现）")
    public Result list() {
        return Result.ok(Collections.emptyList());
    }
}
