package com.bilike.web.service.impl;

import com.bilike.common.utils.MinioStorageUtil;
import com.bilike.common.utils.Result;
import com.bilike.model.constant.WebRedisConstants;
import com.bilike.model.dto.GetOssStsParamDTO;
import com.bilike.web.service.OssStsService;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 对象存储临时凭证服务实现。
 */
@Service
public class OssStsServiceImpl implements OssStsService {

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
     * 获取图片上传所需的 OSS 临时凭证。
     *
     * @param userId 用户 ID
     * @param getOssStsParam OSS 临时凭证请求参数
     * @return 图片上传临时凭证响应
     */
    @Override
    public Result getOssStsImage(Long userId, GetOssStsParamDTO getOssStsParam) {
        // 判断字段是否为type: avatar-头像 background-背景图 dynamicImage-动态图片 chatImage-聊天图片 commentImage-评论图片其中之一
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

    /**
     * 获取视频上传所需的 OSS 临时凭证。
     *
     * @param userId 用户 ID
     * @param suffix 文件后缀名
     * @return 视频上传临时凭证响应
     */
    @Override
    public Result getOssStsVideo(Long userId, String suffix) {
        String fileName = minioStorageUtil.getFileName(suffix, "video");
        long score = System.currentTimeMillis() + 1000 * 60 * 60;
        stringRedisTemplate.opsForZSet().add(WebRedisConstants.FILE_UPLOAD_RECORD_KEY, userId + ":" + fileName, score);
        Map<String, Object> credentials = minioStorageUtil.getUploadCredentials(minioStorageUtil.getVideoBucket(), fileName);
        return Result.ok(credentials);
    }

    /**
     * 检查对象存储中文件是否存在或上传参数是否合法。
     *
     * @param userId 用户 ID
     * @param fileName 文件名称
     * @return 文件是否合法或存在
     */
    @Override
    public boolean checkFile(Long userId, String fileName) {
        ZSetOperations<String, String> zSetOperations = stringRedisTemplate.opsForZSet();
        Double score = zSetOperations.score(WebRedisConstants.FILE_UPLOAD_RECORD_KEY, userId + ":" + fileName);
        return score != null;
    }

    /**
     * 标记文件上传完成并触发后续处理。
     *
     * @param userId 用户 ID
     * @param fileName 文件名称
     */
    @Override
    public void FinishFileUpload(Long userId, String fileName) {
        stringRedisTemplate.opsForZSet().remove(WebRedisConstants.FILE_UPLOAD_RECORD_KEY, userId + ":" + fileName);
    }
}
