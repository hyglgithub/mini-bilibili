package com.bilike.web.service.impl;

import com.bilike.common.utils.RedisCache;
import com.bilike.common.utils.SseEmitterUtil;
import com.bilike.model.constant.WebRedisConstants;
import com.bilike.model.enums.LikeType;
import com.bilike.model.enums.NoticeType;
import com.bilike.web.service.NoticeService;
import jakarta.annotation.Resource;
import org.redisson.Redisson;
import org.redisson.api.RLock;
import org.springframework.stereotype.Service;

/**
 * 站内通知服务实现。
 */
@Service
public class NoticeServiceImpl implements NoticeService {

    /**
     * 注入的 Redis 缓存工具
     */
    @Resource
    RedisCache redisCache;
    /**
     * 注入的redisson
     */
    @Resource
    Redisson redisson;

    /**
     * 发送站内通知。
     *
     * @param userId 用户 ID
     * @param ResourceId ResourceId 参数
     * @param noticetype 通知
     */
    private void sendNotice(Long userId, Long ResourceId,NoticeType noticetype) throws InterruptedException {
        // 动态通知
        if (noticetype.getValue() == NoticeType.DYNAMIC.getValue()) {
            SseEmitterUtil.sendMessage(String.valueOf(userId), "DynamicNotice");
            redisCache.setCacheMapValue(WebRedisConstants.DYNAMIC_NOTICE_KEY + userId, String.valueOf(ResourceId),
                    1);
        }
        // 评论通知
        else if (noticetype.getValue() == NoticeType.COMMENT.getValue()) {
            SseEmitterUtil.sendMessage(String.valueOf(userId), "CommentNotice");
            redisCache.setCacheMapValue(WebRedisConstants.COMMENT_NOTICE_KEY + userId, String.valueOf(ResourceId),
                    1);
        }
        // 点赞通知
        else if (noticetype.getValue() == NoticeType.LIKE.getValue()) {
            SseEmitterUtil.sendMessage(String.valueOf(userId), "LikeNotice");
            redisCache.setCacheMapValue(WebRedisConstants.LIKE_NOTICE_KEY + userId, String.valueOf(ResourceId),
                    1);
        }
        // 聊天通知
        else if (noticetype.getValue() == NoticeType.CHAT.getValue()) {
            SseEmitterUtil.sendMessage(String.valueOf(userId), "ChatNotice");
            RLock lock = redisson.getLock(WebRedisConstants.CHAT_NOTICE_LOCK_KEY + userId);
            if (lock.tryLock()) {
                int count = redisCache.getCacheMapValue(WebRedisConstants.CHAT_NOTICE_KEY + userId,
                        String.valueOf(ResourceId));
                count++;
                redisCache.setCacheMapValue(WebRedisConstants.CHAT_NOTICE_KEY + userId, String.valueOf(ResourceId),
                        count);
            }
            else {
                // 锁被占用，重新发送通知
                // 休息一段时间再重新发送
                Thread.sleep(100);
                sendNotice(userId, ResourceId, noticetype);
            }
            lock.unlock();
        }
    }

    /**
     * 发送动态与视频发布通知。
     *
     * @param userId 用户 ID
     */
    @Override
    public void sendNoticeWhenSendDynamicAndVideo(Long userId) {

    }

    /**
     * 发送评论与回复通知。
     *
     * @param userId 用户 ID
     * @param commentId 评论 ID
     * @param replyId 被回复评论 ID
     */
    @Override
    public void sendNoticeWhenComment(Long userId, Long commentId, Long replyId) {

    }

    /**
     * 发送点赞通知。
     *
     * @param userId 用户 ID
     * @param Id ID
     * @param likeType 点赞目标类型
     */
    @Override
    public void sendNoticeWhenLike(Long userId, Long Id, LikeType likeType) {

    }

    /**
     * 发送私信通知。
     *
     * @param userId 用户 ID
     */
    @Override
    public void sendNoticeWhenChat(Long userId) {

    }
}
