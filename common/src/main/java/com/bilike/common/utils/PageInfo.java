package com.bilike.common.utils;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页结果封装，包含总条数、总页数与当前页数据。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageInfo<T> {
    /**
     * 分页记录列表
     */
    private List<T> records;
    /**
     * 总记录数
     */
    private Long total;

    /**
     * 构造兼容前端结构的分页结果。
     *
     * @param page 页码
     * @return 分页对象
     */
    public static<T> PageInfo<T> restPage(IPage<T> page) {
        PageInfo<T> result = new PageInfo<T>();
        result.setRecords(page.getRecords());
        result.setTotal(page.getTotal());
        return result;
    }

    /**
     * 构造兼容前端结构的分页结果。
     *
     * @param page 页码
     * @return 分页对象
     */
    public static<T> PageInfo<T> restPage(Page<T> page) {
        PageInfo<T> result = new PageInfo<T>();
        result.setRecords(page.getRecords());
        result.setTotal(page.getTotal());
        return result;
    }
}
