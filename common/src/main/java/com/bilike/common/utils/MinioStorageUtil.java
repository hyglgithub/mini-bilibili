package com.bilike.common.utils;

import cn.hutool.core.lang.UUID;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.http.Method;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * MinIO 文件上传、删除与临时凭证管理工具。
 */
@Component
public class MinioStorageUtil {

    /**
     * 临时访问链接有效期（秒）
     */
    private static final int EXPIRY_SECONDS = 900;

    /**
     * 注入的 MinIO 客户端
     */
    @Resource
    private MinioClient minioClient;

    /**
     * 对象存储服务地址
     */
    @Value("${minio.endpoint}")
    private String endpoint;

    /**
     * 媒资文件存储桶
     */
    @Value("${minio.bucket.mediafiles}")
    private String mediaBucket;

    /**
     * 视频文件存储桶
     */
    @Value("${minio.bucket.videofiles}")
    private String videoBucket;

    /**
     * 获取文件名称。
     *
     * @param fileSuffix 后缀名，如 png
     * @param dir 目录，如 avatar / video
     * @return 字符串结果
     */
    public String getFileName(String fileSuffix, String dir) {
        String fileName = dir + "/" + UUID.randomUUID() + "." + fileSuffix;
        if (exists(mediaBucket, fileName) || exists(videoBucket, fileName)) {
            return getFileName(fileSuffix, dir);
        }
        return fileName;
    }

    /**
     * 判断对象存储中指定文件是否存在。
     *
     * @param bucket bucket 参数
     * @param objectName 名称
     * @return 是否执行成功
     */
    public boolean exists(String bucket, String objectName) {
        try {
            return minioClient.statObject(
                    StatObjectArgs.builder().bucket(bucket).object(objectName).build()) != null;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 删除对象存储中的指定文件。
     *
     * @param bucket bucket 参数
     * @param objectName 名称
     */
    public void deleteFile(String bucket, String objectName) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder().bucket(bucket).object(objectName).build());
        } catch (Exception e) {
            throw new RuntimeException("删除 MinIO 文件失败: " + objectName, e);
        }
    }

    /**
     * 获取对象存储上传凭证。
     *
     * @param bucket bucket 参数
     * @param fileName 文件名称
     * @return 键值映射结果
     */
    public Map<String, Object> getUploadCredentials(String bucket, String fileName) {
        String uploadUrl;
        try {
            uploadUrl = minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.PUT)
                            .bucket(bucket)
                            .object(fileName)
                            .expiry(EXPIRY_SECONDS)
                            .build());
        } catch (Exception e) {
            throw new RuntimeException("生成 MinIO 预签名上传地址失败: " + fileName, e);
        }

        return Map.of(
                "uploadUrl", uploadUrl,
                "method", "PUT",
                "bucket", bucket,
                "publicUrl", endpoint + "/" + bucket + "/" + fileName);
    }

    /**
     * 获取媒资存储桶名称。
     *
     * @return 媒资存储桶名称
     */
    public String getMediaBucket() {
        return mediaBucket;
    }

    /**
     * 获取视频存储桶名称。
     *
     * @return 视频存储桶名称
     */
    public String getVideoBucket() {
        return videoBucket;
    }
}
