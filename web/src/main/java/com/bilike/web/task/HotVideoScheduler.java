package com.bilike.web.task;

import com.bilike.web.service.VideoHotnessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 热门视频榜单定时更新调度器（由 bili.task.enabled 控制）。
 */
@Component
@ConditionalOnProperty(name = "bili.task.enabled", havingValue = "true")
public class HotVideoScheduler {

    /**
     * 视频Hotness服务
     */
    @Autowired
    private VideoHotnessService videoHotnessService;

    /**
     * 更新热门视频缓存列表。
     */
    public void updateHotVideos() {
        videoHotnessService.updateAllVideosHotness();
    }
}
