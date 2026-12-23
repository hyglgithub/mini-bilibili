package com.bilike.web.service;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.bilike.model.entity.Video;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

/**
 * 视频热度计算服务接口。
 */
@Service
public class VideoHotnessService {

    /**
     * 热度衰减半衰期（秒）
     */
    private static final double HALF_LIFE = 86400;
    /**
     * 点赞
     */
    private static final double LIKE_WEIGHT = 0.4;
    /**
     * 浏览行为权重
     */
    private static final double VIEW_WEIGHT = 0.3;
    /**
     * 分享
     */
    private static final double SHARE_WEIGHT = 0.2;
    /**
     * 收藏
     */
    private static final double COLLECT_WEIGHT = 0.1;

    /**
     * 视频服务
     */
    @Autowired
    private VideoService videoService;
    /**
     * 注入的 Redis 模板
     */
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 计算单个视频的实时热度值。
     *
     * @param video 视频对象
     * @return double对象
     */
    public double calculateVideoHotness(Video video) {
        long likes = Long.parseLong(video.getLikes());
        long views = video.getViewCount();
        long shares = Long.parseLong(video.getShares());
        long collects = Long.parseLong(video.getCollections());
        long timeDifference = Instant.now().getEpochSecond()
                - video.getCreateTime().toEpochSecond(ZoneId.systemDefault().getRules().getOffset(Instant.now()));
        double timeFactor = Math.pow(0.5, (double) timeDifference / HALF_LIFE);
        double weight = (likes * LIKE_WEIGHT) + (views * VIEW_WEIGHT)
                + (shares * SHARE_WEIGHT) + (collects * COLLECT_WEIGHT);
        return weight * timeFactor;
    }

    /**
     * 更新热门视频榜单排名。
     *
     * @param video 视频对象
     */
    public void updateHotVideoRank(Video video) {
        double hotness = calculateVideoHotness(video);
        redisTemplate.opsForZSet().add("hot:rank", video.getId().toString(), hotness);
        if (hotness > 50) {
            redisTemplate.opsForSet().add("hot:video", video.getId().toString());
        }
    }

    /**
     * 批量更新全部视频热度。
     */
    public void updateAllVideosHotness() {
        List<Video> allVideos = videoService.list(new LambdaUpdateWrapper<>());
        for (Video video : allVideos) {
            updateHotVideoRank(video);
        }
    }
}
