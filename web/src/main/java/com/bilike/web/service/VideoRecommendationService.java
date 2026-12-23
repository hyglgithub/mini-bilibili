package com.bilike.web.service;

import com.bilike.model.constant.RedisConstants;
import com.bilike.model.entity.Video;
import com.bilike.model.entity.VideoTagMap;
import com.bilike.model.entity.VideoTags;
import com.bilike.web.mapper.VideoMapper;
import com.bilike.web.mapper.VideoTagMapMapper;
import com.bilike.web.mapper.VideoTagsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 基于真实用户行为的视频推荐服务。
 */
@Service
public class VideoRecommendationService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private VideoMapper videoMapper;

    @Autowired
    private VideoTagMapMapper videoTagMapMapper;

    @Autowired
    private VideoTagsMapper videoTagsMapper;

    /**
     * 根据用户点赞、投币、收藏过的视频标签计算兴趣权重，返回按相关度排序的候选视频 ID。
     *
     * @param userId 用户 ID
     * @param viewedVideos 已浏览视频 ID
     * @return 推荐视频 ID 列表
     */
    public List<String> recommendVideos(String userId, Set<String> viewedVideos) {
        List<Video> videos = videoMapper.selectList(null);
        Map<Integer, String> tagNames = new HashMap<>();
        for (VideoTags tag : videoTagsMapper.selectList(null)) {
            tagNames.put(tag.getId(), tag.getName());
        }
        Map<Integer, List<String>> tagsByVideo = new HashMap<>();
        for (VideoTagMap map : videoTagMapMapper.selectList(null)) {
            String name = tagNames.get(map.getTagId());
            if (name != null) {
                tagsByVideo.computeIfAbsent(map.getVideoId(), k -> new ArrayList<>()).add(name);
            }
        }

        Map<String, Double> interest = new HashMap<>();
        Set<String> interacted = new HashSet<>(viewedVideos);
        collectBehavior(RedisConstants.VIDEO_LIKE_KEY, userId, 1.0, tagsByVideo, interest, interacted);
        collectBehavior(RedisConstants.VIDEO_COIN_KEY, userId, 1.5, tagsByVideo, interest, interacted);
        collectBehavior(RedisConstants.USER_COLLECTION_KEY + userId + ":", null, 2.0, tagsByVideo, interest, interacted);
        if (interest.isEmpty()) {
            return List.of();
        }

        return videos.stream()
                .filter(v -> !interacted.contains(v.getId().toString()))
                .map(v -> {
                    double score = tagsByVideo.getOrDefault(v.getId(), List.of()).stream()
                            .mapToDouble(tag -> interest.getOrDefault(tag, 0.0)).sum();
                    return new ScoredVideo(v.getId(), score + Math.min(v.getViewCount() == null ? 0 : v.getViewCount(), 10000) / 10000.0);
                })
                .filter(s -> s.score > 0)
                .sorted(Comparator.comparingDouble(ScoredVideo::score).reversed())
                .limit(12)
                .map(s -> String.valueOf(s.id))
                .toList();
    }

    private void collectBehavior(String prefix, String userId, double weight,
                                 Map<Integer, List<String>> tagsByVideo,
                                 Map<String, Double> interest, Set<String> interacted) {
        Set<String> keys = redisTemplate.keys(prefix + "*");
        if (keys == null) {
            return;
        }
        for (String key : keys) {
            Set<String> videoIds;
            if (userId == null) {
                videoIds = redisTemplate.opsForZSet().range(key, 0, -1);
            } else {
                if (redisTemplate.opsForZSet().score(key, userId) == null) {
                    continue;
                }
                videoIds = Set.of(key.substring(prefix.length()));
            }
            if (videoIds == null) {
                continue;
            }
            for (String videoId : videoIds) {
                interacted.add(videoId);
                try {
                    List<String> tags = tagsByVideo.get(Integer.valueOf(videoId));
                    if (tags != null) {
                        tags.forEach(tag -> interest.merge(tag, weight, Double::sum));
                    }
                } catch (NumberFormatException ignored) {
                    // 忽略非数字键
                }
            }
        }
    }

    private record ScoredVideo(Integer id, double score) {
    }
}
