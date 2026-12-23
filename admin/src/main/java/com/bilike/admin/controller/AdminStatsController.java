package com.bilike.admin.controller;

import com.bilike.admin.service.AdminStatsService;
import com.bilike.common.utils.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 管理端平台统计接口控制器，提供数据总览查询。
 */
@RestController
@Validated
@RequestMapping("/api/v1/admin")
@Tag(name = "管理端统计")
@RequiredArgsConstructor
public class AdminStatsController {

    /**
     * 管理端统计服务
     */
    private final AdminStatsService adminStatsService;

    /**
     * 平台数据总览（需 video:list 权限）。
     *
     * @return 统一响应结果
     */
    @GetMapping("/overview")
    @PreAuthorize("hasAuthority('video:list')")
    @Operation(summary = "平台数据总览（需 video:list 权限）")
    public Result overview() {
        return Result.ok(adminStatsService.overview());
    }
}
