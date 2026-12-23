package com.bilike.web.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;

// Redis 系统标签库服务
/**
 * 系统标签缓存服务接口。
 */
@Service
public class RedisSystemTagsService {

    /**
     * 注入的 Redis 模板
     */
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    // 获取标签下的视频集合
    /**
     * 根据标签 ID 查询关联视频。
     *
     * @param tagId 标签 ID
     * @return Set<String>对象
     */
    public Set<String> getVideosByTagId(String tagId) {
        String key = "system:stock:" + tagId;
        return redisTemplate.opsForSet().members(key);
    }

    // 添加视频到标签
    /**
     * 建立视频与标签的关联。
     *
     * @param tagId 标签 ID
     * @param videoId 视频 ID
     */
    public void addVideoToTag(String tagId, String videoId) {
        String key = "system:stock:" + tagId;
        redisTemplate.opsForSet().add(key, videoId);
    }
}