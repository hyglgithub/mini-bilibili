package com.bilike.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MyOperation {

    private Boolean isLike;

    private Boolean isCoin;

    private Boolean isCollect;
}
