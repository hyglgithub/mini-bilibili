package com.bilike.admin.vo;

import lombok.Data;

/**
 * 管理端字典项展示对象。
 */
@Data
public class AdminDictionaryVO {

    /**
     * 字典项主键
     */
    private Integer id;

    /**
     * 字典项名称
     */
    private String name;
}
