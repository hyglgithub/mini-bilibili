package com.bilike.model.vo;

import com.bilike.model.entity.VideoCollections;
import lombok.Data;

import java.util.Set;

/**
 * 视频收藏夹视图对象。
 */
@Data
public class CollectionVO {

    private VideoCollections videoCollections;

    private Set<String> videoList;

}
