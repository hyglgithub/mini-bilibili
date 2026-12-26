package com.bilike.admin.controller;

import com.bilike.admin.dto.AdminVideoStatusDTO;
import com.bilike.admin.service.AdminVideoService;
import com.bilike.admin.vo.AdminVideoVO;
import com.bilike.common.utils.Result;
import com.bilike.model.vo.PageResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端视频审核接口控制器。
 */
@RestController
@Validated
@RequestMapping("/api/admin/videos")
@Tag(name = "管理端视频审核")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('video:list')")
public class AdminVideoController {

    /**
     * 管理端视频审核服务
     */
    private final AdminVideoService adminVideoService;

    /**
     * 分页查询视频（支持按状态与标题筛选）。
     *
     * @param statusId 视频状态，null 表示全部
     * @param keyword 标题关键字
     * @param pageNo 页码
     * @param pageSize 每页条数
     * @return 统一响应结果
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询视频（需 video:list 权限）")
    public Result page(
            @RequestParam(required = false) Integer statusId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.ok(adminVideoService.pageVideos(statusId, keyword, pageNo, pageSize));
    }

    /**
     * 审核或调整视频状态。
     *
     * @param id 视频主键
     * @param body 状态参数
     * @return 统一响应结果
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "审核或调整视频状态（需 video:list 权限）")
    public Result updateStatus(@PathVariable Integer id, @Valid @RequestBody AdminVideoStatusDTO body) {
        adminVideoService.updateStatus(id, body.getStatusId());
        return Result.ok(null);
    }
}
