package com.bilike.web.task;

import com.bilike.web.service.VideoHotnessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** 视频热度更新调度（由 bili.task.enabled 开关控制，默认关闭）。 */
@Component
@ConditionalOnProperty(name = "bili.task.enabled", havingValue = "true")
public class HotVideoScheduler {

    @Autowired
    private VideoHotnessService videoHotnessService;

    public void updateHotVideos() {
        videoHotnessService.updateAllVideosHotness();
    }
}
