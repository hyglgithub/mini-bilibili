package com.bilike.web.controller;

import com.bilike.web.service.HotRankService;
import com.bilike.web.service.HotVideoPushService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 热门视频接口控制器。
 */
@RestController
@Validated
@RequestMapping("/api/v1/discovery/hot-videos")
public class HotVideoController {

    /**
     * 热门视频Push服务
     */
    @Autowired
    private HotVideoPushService hotVideoPushService;

    /**
     * 注入的热门榜单服务
     */
    @Autowired
    private HotRankService hotRankService;

    // 获取热门视频
    /**
     * 获取热门视频列表。
     *
     * @return 对象列表
     */
    @GetMapping("/push")
    public List<String> getHotVideos() {
        return hotVideoPushService.getHotVideos();
    }

    // 获取热度排行榜
    /**
     * 查询热门视频排行榜。
     *
     * @return 对象列表
     */
    @GetMapping("/rank")
    public List<String> getHotRank() {
        return hotRankService.getHotRank();
    }
}
