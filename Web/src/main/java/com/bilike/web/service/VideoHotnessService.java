package com.bilike.web.service;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.bilike.model.entity.Video;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

@Service
public class VideoHotnessService {

    private static final double HALF_LIFE = 86400;
    private static final double LIKE_WEIGHT = 0.4;
    private static final double VIEW_WEIGHT = 0.3;
    private static final double SHARE_WEIGHT = 0.2;
    private static final double COLLECT_WEIGHT = 0.1;

    @Autowired
    private VideoService videoService;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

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

    public void updateHotVideoRank(Video video) {
        double hotness = calculateVideoHotness(video);
        redisTemplate.opsForZSet().add("hot:rank", video.getId().toString(), hotness);
        if (hotness > 50) {
            redisTemplate.opsForSet().add("hot:video", video.getId().toString());
        }
    }

    public void updateAllVideosHotness() {
        List<Video> allVideos = videoService.list(new LambdaUpdateWrapper<>());
        for (Video video : allVideos) {
            updateHotVideoRank(video);
        }
    }
}
