package com.bilike.admin.service.impl;

import com.bilike.admin.mapper.AdminStatsMapper;
import com.bilike.admin.service.AdminStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 管理端统计服务实现，聚合各业务表统计指标。
 */
@Service
@RequiredArgsConstructor
public class AdminStatsServiceImpl implements AdminStatsService {

    /**
     * 管理端统计数据访问接口
     */
    private final AdminStatsMapper adminStatsMapper;

    /**
     * 查询平台数据总览指标。
     *
     * @return 键值映射结果
     */
    @Override
    public Map<String, Long> overview() {
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("users", adminStatsMapper.countUsers());
        stats.put("videos", adminStatsMapper.countVideos());
        stats.put("comments", adminStatsMapper.countComments());
        stats.put("collections", adminStatsMapper.countCollections());
        return stats;
    }
}
