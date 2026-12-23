package com.bilike.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bilike.common.utils.Result;
import com.bilike.model.entity.VideoComments;

import java.util.List;

/**
 * 视频评论表 服务类。
 */
public interface VideoCommentsService extends IService<VideoComments> {

    /**
     * 分页查询视频评论。
     *
     * @param videoId 视频 ID
     * @param pageNum 分页
     * @param pageSize 分页
     * @param order order 参数
     * @return 统一响应结果
     */
    Result pageComment(Integer videoId, Integer pageNum, Integer pageSize, Integer order);

    /**
     * 发表视频评论或回复。
     *
     * @param comments 评论
     * @return 统一响应结果
     */
    Result addComment(VideoComments comments);

    /**
     * 删除指定视频评论。
     *
     * @param commentIds 评论
     * @return 统一响应结果
     */
    Result deleteComment(List<Integer> commentIds);

    /**
     * 评论点赞与取消点赞。
     *
     * @param commentId 评论 ID
     * @return 统一响应结果
     */
    Result likeComment(Integer commentId);
}
