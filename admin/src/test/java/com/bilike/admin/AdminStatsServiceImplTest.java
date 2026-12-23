package com.bilike.admin;

import com.bilike.admin.mapper.AdminStatsMapper;
import com.bilike.admin.service.impl.AdminStatsServiceImpl;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * AdminStatsServiceImplTest 组件。
 */
class AdminStatsServiceImplTest {

    @Test
    /**
     * 验证总览接口聚合四项统计指标。
     */
    void overviewAggregatesAllFourCounters() {
        AdminStatsMapper mapper = (AdminStatsMapper) Proxy.newProxyInstance(
                AdminStatsMapper.class.getClassLoader(),
                new Class<?>[]{AdminStatsMapper.class},
                (p, m, a) -> switch (m.getName()) {
                    case "countUsers" -> 2L;
                    case "countVideos" -> 10L;
                    case "countComments" -> 25L;
                    case "countCollections" -> 3L;
                    default -> 0L;
                });
        Map<String, Long> stats = new AdminStatsServiceImpl(mapper).overview();
        assertEquals(2L, stats.get("users"));
        assertEquals(10L, stats.get("videos"));
        assertEquals(25L, stats.get("comments"));
        assertEquals(3L, stats.get("collections"));
    }
}
