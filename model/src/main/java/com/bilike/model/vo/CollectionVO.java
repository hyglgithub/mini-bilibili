package com.bilike.model.vo;

import com.bilike.model.entity.VideoCollections;
import lombok.Data;

import java.util.Set;

@Data
public class CollectionVO {

    private VideoCollections videoCollections;

    private Set<String> videoList;

}
