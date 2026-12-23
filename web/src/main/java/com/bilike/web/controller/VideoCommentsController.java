package com.bilike.web.controller;


import com.bilike.common.utils.Result;
import com.bilike.model.entity.VideoComments;
import com.bilike.web.service.VideoCommentsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 视频评论表 前端控制器。
 */
@Tag(name = "视频评论接口")
@RestController
@Validated
@RequestMapping("/api/v1/comments")
public class VideoCommentsController {

    /**
     * comments服务
     */
    @Autowired
    private VideoCommentsService commentsService;

    /**
     * 分页查询视频评论。
     *
     * @param videoId 视频 ID
     * @param pageNum 分页
     * @param pageSize 分页
     * @param order order 参数
     * @return 统一响应结果
     */
    @Operation(summary = "分页查询视频评论")
    @GetMapping("/page")
    public Result pageComment(@Schema(description = "视频id") Integer videoId,
                              @Schema(description = "当前页") @RequestParam(defaultValue = "1") Integer pageNum,
                              @Schema(description = "每页大小") @RequestParam(defaultValue = "10") Integer pageSize,
                              @Schema(description = "排序方式,1最热，2最新") @RequestParam(defaultValue = "1") Integer order){
        return commentsService.pageComment(videoId, pageNum, pageSize, order);
    }

    /**
     * 添加评论。
     *
     * @param comments 评论
     * @return 统一响应结果
     */
    @Operation(summary = "添加评论")
    @PostMapping
    public Result addComment(@Valid @RequestBody VideoComments comments){
        return commentsService.addComment(comments);
    }

    /**
     * 批量删除评论。
     *
     * @param commentIds 评论
     * @return 统一响应结果
     */
    @Operation(summary = "批量删除评论")
    @DeleteMapping("/{commentIds}")
    public Result deleteComment(@PathVariable List<Integer> commentIds){
        return commentsService.deleteComment(commentIds);
    }

    /**
     * 评论的点赞。
     *
     * @param commentId 评论 ID
     * @return 统一响应结果
     */
    @Operation(summary = "评论的点赞")
    @GetMapping("/{commentId}")
    public Result likeComment(@Schema(description = "评论id") @PathVariable Integer commentId){
        return commentsService.likeComment(commentId);
    }


}
