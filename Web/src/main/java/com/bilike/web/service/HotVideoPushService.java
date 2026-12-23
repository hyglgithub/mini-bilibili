package com.bilike.web.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class HotVideoPushService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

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
