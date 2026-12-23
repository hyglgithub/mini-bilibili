package com.bilike.web.service.impl;

import com.bilike.common.utils.MinioStorageUtil;
import com.bilike.common.utils.Result;
import com.bilike.model.constant.WebRedisConstants;
import com.bilike.model.dto.GetOssStsParam;
import com.bilike.web.service.OssStsService;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class OssStsServiceImpl implements OssStsService {

    @Resource
    MinioStorageUtil minioStorageUtil;
    @Resource
    StringRedisTemplate stringRedisTemplate;

    @Override
    public Result getOssStsImage(Long userId, GetOssStsParam getOssStsParam) {
        //判断字段是否为type: avatar-头像 background-背景图 dynamicImage-动态图片 chatImage-聊天图片 commentImage-评论图片其中之一
        List<String> validTypes = Arrays.asList("avatar", "background", "dynamicImage", "chatImage", "commentImage");
        if (validTypes.contains(getOssStsParam.getType())) {
            String fileName = minioStorageUtil.getFileName(getOssStsParam.getSuffix(), getOssStsParam.getType());
            long score = System.currentTimeMillis() + 1000 * 60 * 60;
            stringRedisTemplate.opsForZSet().add(WebRedisConstants.FILE_UPLOAD_RECORD_KEY, fileName, score);
            Map<String, Object> credentials = minioStorageUtil.getUploadCredentials(minioStorageUtil.getMediaBucket(), fileName);
            return Result.ok(credentials);
        }
        return Result.failed("type参数错误");
    }

    @Override
    public Result getOssStsVideo(Long userId, String suffix) {
        String fileName = minioStorageUtil.getFileName(suffix, "video");
        long score = System.currentTimeMillis() + 1000 * 60 * 60;
        stringRedisTemplate.opsForZSet().add(WebRedisConstants.FILE_UPLOAD_RECORD_KEY, userId + ":" + fileName, score);
        Map<String, Object> credentials = minioStorageUtil.getUploadCredentials(minioStorageUtil.getVideoBucket(), fileName);
        return Result.ok(credentials);
    }

    @Override
    public boolean checkFile(Long userId, String fileName) {
        ZSetOperations<String, String> zSetOperations = stringRedisTemplate.opsForZSet();
        Double score = zSetOperations.score(WebRedisConstants.FILE_UPLOAD_RECORD_KEY, userId + ":" + fileName);
        return score != null;
    }

    @Override
    public void FinishFileUpload(Long userId, String fileName) {
        stringRedisTemplate.opsForZSet().remove(WebRedisConstants.FILE_UPLOAD_RECORD_KEY, userId + ":" + fileName);
    }
}
