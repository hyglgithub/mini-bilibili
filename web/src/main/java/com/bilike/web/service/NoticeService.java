package com.bilike.web.service;

import com.bilike.model.enums.LikeType;
import org.springframework.stereotype.Service;

/**
 * 站内通知服务接口。
 */
@Service
public interface NoticeService {

    /**
     * 发送动态与视频发布通知。
     *
     * @param userId 用户 ID
     */
    void sendNoticeWhenSendDynamicAndVideo(Long userId);

    /**
     * 发送评论与回复通知。
     *
     * @param userId 用户 ID
     * @param commentId 评论 ID
     * @param replyId 被回复评论 ID
     */
    void sendNoticeWhenComment(Long userId, Long commentId, Long replyId);

    /**
     * 发送点赞通知。
     *
     * @param userId 用户 ID
     * @param Id ID
     * @param likeType 点赞目标类型
     */
    void sendNoticeWhenLike(Long userId, Long Id, LikeType likeType);

    /**
     * 发送私信通知。
     *
     * @param userId 用户 ID
     */
    void sendNoticeWhenChat(Long userId);
}
