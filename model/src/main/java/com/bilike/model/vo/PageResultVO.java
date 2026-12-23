package com.bilike.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 通用分页查询结果封装。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResultVO<T> implements Serializable {
    /**
     * 对象列表
     */
    private List<T> items;
    /**
     * 数量
     */
    private long counts;
    /**
     * 页码
     */
    private long page;
    /**
     * 分页
     */
    private long pageSize;
}
