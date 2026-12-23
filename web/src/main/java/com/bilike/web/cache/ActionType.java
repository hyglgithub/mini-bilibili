package com.bilike.web.cache;

/**
 * 用户行为类型枚举。
 */
public class ActionType {
    /**
     * 访问行为
     */
    public static final Integer VISIT = 1;     // 访问
    /**
     * 点赞
     */
    public static final Integer LIKE = 2;      // 点赞
    /**
     * 收藏行为
     */
    public static final Integer FAVORITE = 3;  // 收藏
    /**
     * 投币
     */
    public static final Integer COIN = 4;      // 投币
    /**
     * 分享
     */
    public static final Integer SHARE = 5;     // 分享
    /**
     * 签到行为
     */
    public static final Integer SIGN_IN = 6;   // 签到

    // 私有构造函数防止实例化
    /**
     * 私有构造函数，防止常量类被实例化。
     */
    private ActionType() {
    }
}
