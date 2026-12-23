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
 * MinIO 对象存储工具：生成预签名 PUT 上传凭证。
 */
@Component
public class MinioStorageUtil {

    private static final int EXPIRY_SECONDS = 900;

    @Resource
    private MinioClient minioClient;

    @Value("${minio.endpoint}")
    private String endpoint;

    @Value("${minio.bucket.mediafiles}")
    private String mediaBucket;

    @Value("${minio.bucket.videofiles}")
    private String videoBucket;

    /**
     * 生成不重复的对象名，保留原 OSS 的目录 + uuid + 后缀格式
     *
     * @param fileSuffix 后缀名，如 png
     * @param dir        目录，如 avatar / video
     */
    public String getFileName(String fileSuffix, String dir) {
        String fileName = dir + "/" + UUID.randomUUID() + "." + fileSuffix;
        if (exists(mediaBucket, fileName) || exists(videoBucket, fileName)) {
            return getFileName(fileSuffix, dir);
        }
        return fileName;
    }

    /**
     * 判断对象是否存在于指定桶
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
     * 删除指定桶中的对象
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
     * 生成 MinIO 预签名上传凭证，前端按 method 将文件 PUT 到 uploadUrl。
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

    public String getMediaBucket() {
        return mediaBucket;
    }

    public String getVideoBucket() {
        return videoBucket;
    }
}
