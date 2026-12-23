package com.bilike.task;

import com.bilike.common.utils.MinioStorageUtil;
import com.bilike.model.constant.WebRedisConstants;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 定时清理对象存储中未关联媒资文件的任务。
 */
@Component
public class CleanOssTask {

    /**
     * 注入的 MinIO 存储工具
     */
    @Resource
    MinioStorageUtil minioStorageUtil;
    /**
     * 注入的stringRedis模板
     */
    @Resource
    StringRedisTemplate stringRedisTemplate;

    /**
     * 清理对象存储中的孤立文件。
     */
    public void cleanOss() {
        long now = System.currentTimeMillis();
        Objects.requireNonNull(stringRedisTemplate.opsForZSet().rangeByScore(WebRedisConstants.FILE_UPLOAD_RECORD_KEY,
                        0, now)).forEach(key -> {
            // key 形如 userId:fileName（视频）或 fileName（图片），取文件名部分
            String fileName = key.contains(":") ? key.substring(key.indexOf(":") + 1) : key;
            // 两个桶都尝试删除，避免残留
            minioStorageUtil.deleteFile(minioStorageUtil.getMediaBucket(), fileName);
            minioStorageUtil.deleteFile(minioStorageUtil.getVideoBucket(), fileName);
            stringRedisTemplate.opsForZSet().remove(WebRedisConstants.FILE_UPLOAD_RECORD_KEY, key);
        });
    }
}
