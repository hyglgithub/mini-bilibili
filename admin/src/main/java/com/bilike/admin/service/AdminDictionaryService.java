package com.bilike.admin.service;

import com.bilike.admin.vo.AdminDictionaryVO;

import java.util.List;

/**
 * 管理端字典维护服务接口。
 */
public interface AdminDictionaryService {

    /**
     * 查询指定类型的字典项。
     *
     * @param kind 字典类型：section/type/tag
     * @return 字典列表
     */
    List<AdminDictionaryVO> list(String kind);

    /**
     * 新增字典项。
     *
     * @param kind 字典类型：section/type/tag
     * @param name 字典名称
     */
    void create(String kind, String name);

    /**
     * 重命名字典项。
     *
     * @param kind 字典类型：section/type/tag
     * @param id 字典主键
     * @param name 新名称
     */
    void rename(String kind, Integer id, String name);
}
