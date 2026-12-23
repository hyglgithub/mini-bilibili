package com.bilike.admin.service;

import java.util.Map;

/**
 * 管理端统计服务接口，定义平台数据总览能力。
 */
public interface AdminStatsService {

    /**
     * 查询平台数据总览指标。
     *
     * @return 键值映射结果
     */
    Map<String, Long> overview();
}
