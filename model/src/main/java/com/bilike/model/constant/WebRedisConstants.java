package com.bilike.model.constant;


/**
 * Web 模块 Redis 键名与过期时间常量。
 */
public class WebRedisConstants {
    /**
     * 文件上传记录key
     */
    public static final String FILE_UPLOAD_RECORD_KEY = "FileUploadRecord:";
    /**
     * 动态通知key
     */
    public static final String DYNAMIC_NOTICE_KEY = "DynamicNotice:";
    /**
     * 评论通知key
     */
    public static final String COMMENT_NOTICE_KEY = "CommentNotice:";
    /**
     * 点赞通知key
     */
    public static final String LIKE_NOTICE_KEY = "LikeNotice:";
    /**
     * 聊天通知key
     */
    public static final String CHAT_NOTICE_KEY = "ChatNotice:";
    /**
     * 聊天通知同对话增加锁key
     */
    public static final String CHAT_NOTICE_LOCK_KEY = "ChatNoticeLock:";
}
