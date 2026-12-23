package com.bilike.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 当前用户对视频的互动状态视图对象。
 */
@Data
@AllArgsConstructor
public class MyOperationVO {

    /**
     * 点赞
     */
    private Boolean isLike;

    /**
     * 投币
     */
    private Boolean isCoin;

    /**
     * 收藏
     */
    private Boolean isCollect;
}
