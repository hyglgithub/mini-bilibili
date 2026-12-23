package com.bilike.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 当前用户对视频的互动状态视图对象。
 */
@Data
@AllArgsConstructor
public class MyOperation {

    private Boolean isLike;

    private Boolean isCoin;

    private Boolean isCollect;
}
