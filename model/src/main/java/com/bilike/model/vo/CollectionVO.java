package com.bilike.model.vo;

import com.bilike.model.entity.VideoCollections;
import lombok.Data;

import java.util.Set;

/**
 * 视频收藏夹视图对象。
 */
@Data
public class CollectionVO {

    /**
     * 视频
     */
    private VideoCollections videoCollections;

    /**
     * 视频
     */
    private Set<String> videoList;

}
