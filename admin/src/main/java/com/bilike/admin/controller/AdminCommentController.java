package com.bilike.admin.controller;

import com.bilike.admin.service.AdminCommentService;
import com.bilike.admin.vo.AdminCommentVO;
import com.bilike.common.utils.Result;
import com.bilike.model.vo.PageResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端评论治理接口控制器。
 */
@RestController
@Validated
@RequestMapping("/api/admin/comments")
@Tag(name = "管理端评论治理")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('video:list')")
public class AdminCommentController {

    /**
     * 管理端评论治理服务
     */
    private final AdminCommentService adminCommentService;

    /**
     * 分页查询评论。
     *
     * @param delFlag 删除标志，null 表示全部
     * @param videoId 视频主键，null 表示全部
     * @param keyword 内容关键字
     * @param pageNo 页码
     * @param pageSize 每页条数
     * @return 统一响应结果
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询评论（需 video:list 权限）")
    public Result page(
            @RequestParam(required = false) Integer delFlag,
            @RequestParam(required = false) Integer videoId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.ok(adminCommentService.pageComments(delFlag, videoId, keyword, pageNo, pageSize));
    }

    /**
     * 软删违规评论。
     *
     * @param id 评论主键
     * @return 统一响应结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "软删评论（需 video:list 权限）")
    public Result delete(@PathVariable Integer id) {
        adminCommentService.deleteComment(id);
        return Result.ok(null);
    }

    /**
     * 恢复评论。
     *
     * @param id 评论主键
     * @return 统一响应结果
     */
    @PutMapping("/{id}/restore")
    @Operation(summary = "恢复评论（需 video:list 权限）")
    public Result restore(@PathVariable Integer id) {
        adminCommentService.restoreComment(id);
        return Result.ok(null);
    }
}
