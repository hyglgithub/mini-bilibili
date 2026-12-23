package com.bilike.model.constant;

/**
 * 通用 Redis 键名与过期时间常量。
 */
public class RedisConstants {
    /**
     * 验证码
     */
    public static final String LOGIN_CODE_KEY = "login:code:";
    /**
     * 验证码
     */
    public static final String VERIFIED_CODE_KEY = "verified:code:";
    /**
     * 验证码
     */
    public static final Long LOGIN_CODE_TTL = 5L;
    /**
     * 验证码
     */
    public static final Long VERIFIED_CODE_TTL = 5L;
    /**
     * 用户
     */
    public static final String LOGIN_USER_KEY = "login:token:";
    /**
     * 用户
     */
    public static final Long LOGIN_USER_TTL = 36000L; // 原来30min

    /**
     * 缓存
     */
    public static final Long CACHE_NULL_TTL = 2L;
    /**
     * 投币
     */
    public static final Long COIN_PAUSE_TTL = 24 * 60L;

    /**
     * 缓存
     */
    public static final Long CACHE_SHOP_TTL = 30L;
    /**
     * 缓存
     */
    public static final String CACHE_SHOP_KEY = "cache:shop:";

    /**
     * LOCK SHOP 键
     */
    public static final String LOCK_SHOP_KEY = "lock:shop:";
    /**
     * 店铺缓存锁过期时间
     */
    public static final Long LOCK_SHOP_TTL = 10L;

    /**
     * SECKILL STOCK 键
     */
    public static final String SECKILL_STOCK_KEY = "seckill:stock:";
    /**
     * 视频
     */
    public static final String VIDEO_LIKE_KEY = "video:like:";
    /**
     * 视频
     */
    public static final String VIDEO_COIN_KEY = "video:coin:";
    /**
     * 视频
     */
    public static final String VIDEO_SHARE_KEY = "video:share:";
    /**
     * 视频
     */
    public static final String VIDEO_COLLECTION_KEY = "video:collection:";
    /**
     * FEED 键
     */
    public static final String FEED_KEY = "feed:";
    /**
     * SHOP GEO 键
     */
    public static final String SHOP_GEO_KEY = "shop:geo:";

    /**
     * 每日奖励
     */
    public static final String USER_SIGN_KEY = "rewards:sign:";
    /**
     * 视频
     */
    public static final String USER_VIDEO_KEY = "rewards:video:";
    /**
     * 用户
     */
    public static final String USER_COIN_KEY = "rewards:coin:";
    /**
     * 用户
     */
    public static final String USER_SHARE_KEY = "rewards:share:";


    /**
     * 收藏夹
     */
    public static final String USER_COLLECTION_KEY = "user:collection:";
    /**
     * 收藏夹
     */
    public static final String COLLECTION_LIKE_KEY = "comment:like:";
}
