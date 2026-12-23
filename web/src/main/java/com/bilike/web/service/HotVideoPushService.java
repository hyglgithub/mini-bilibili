package com.bilike.web.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 热门视频定时推送服务接口。
 */
@Service
public class HotVideoPushService {

    /**
     * 注入的 Redis 模板
     */
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 获取热门视频列表。
     *
     * @return 对象列表
     */
    public List<String> getHotVideos() {
        Set<Object> members = redisTemplate.opsForSet().members("hot:video");
        Set<String> hotVideos = members == null ? null : members.stream()
                .map(Object::toString)
                .collect(Collectors.toSet());

        if (hotVideos == null || hotVideos.size() < 5) {
            return List.of("video1", "video2", "video3", "video4", "video5");
        }

        List<String> list = new ArrayList<>(hotVideos);
        Collections.shuffle(list);
        return list.subList(0, Math.min(list.size(), 10));
    }
}
