package com.bilike.admin.service.impl;

import com.bilike.admin.mapper.AdminManageMapper;
import com.bilike.admin.service.AdminDictionaryService;
import com.bilike.admin.vo.AdminDictionaryVO;
import com.bilike.common.exception.BiLikeException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * 管理端字典维护服务实现。
 */
@Service
@RequiredArgsConstructor
public class AdminDictionaryServiceImpl implements AdminDictionaryService {

    /**
     * 管理端数据访问接口
     */
    private final AdminManageMapper adminManageMapper;

    /**
     * 查询指定类型的字典项。
     *
     * @param kind 字典类型：section/type/tag
     * @return 字典列表
     */
    @Override
    public List<AdminDictionaryVO> list(String kind) {
        return switch (kind(kind)) {
            case "section" -> adminManageMapper.selectSections();
            case "type" -> adminManageMapper.selectTypes();
            default -> adminManageMapper.selectTags();
        };
    }

    /**
     * 新增字典项。
     *
     * @param kind 字典类型：section/type/tag
     * @param name 字典名称
     */
    @Override
    @Transactional
    public void create(String kind, String name) {
        String normalized = kind(kind);
        String value = requireName(name);
        int rows = switch (normalized) {
            case "section" -> adminManageMapper.insertSection(value);
            case "type" -> adminManageMapper.insertType(value);
            default -> adminManageMapper.insertTag(value);
        };
        if (rows == 0) {
            throw new BiLikeException("新增字典失败");
        }
    }

    /**
     * 重命名字典项。
     *
     * @param kind 字典类型：section/type/tag
     * @param id 字典主键
     * @param name 新名称
     */
    @Override
    @Transactional
    public void rename(String kind, Integer id, String name) {
        if (id == null || id < 1) {
            throw new BiLikeException("字典编号不合法");
        }
        String normalized = kind(kind);
        String value = requireName(name);
        int rows = switch (normalized) {
            case "section" -> adminManageMapper.updateSection(id, value);
            case "type" -> adminManageMapper.updateType(id, value);
            default -> adminManageMapper.updateTag(id, value);
        };
        if (rows == 0) {
            throw new BiLikeException("字典项不存在");
        }
    }

    /**
     * 校验字典类型白名单。
     *
     * @param kind 字典类型
     * @return 规范化类型
     */
    private String kind(String kind) {
        if (kind == null || !Set.of("section", "type", "tag").contains(kind)) {
            throw new BiLikeException("字典类型不合法");
        }
        return kind;
    }

    /**
     * 校验字典名称。
     *
     * @param name 字典名称
     * @return 去空白后的名称
     */
    private String requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new BiLikeException("字典名称不能为空");
        }
        return name.trim();
    }
}
