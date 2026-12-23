package com.bilike.common.config;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MinIO 对象存储客户端配置。
 */
@Configuration
public class MinioConfig {


    /**
     * 对象存储服务地址
     */
    @Value("${minio.endpoint}")
    private String endpoint;
    /**
     * 对象存储访问密钥
     */
    @Value("${minio.accessKey}")
    private String accessKey;
    /**
     * 对象存储私有密钥
     */
    @Value("${minio.secretKey}")
    private String secretKey;

    /**
     * 构造 MinIO 客户端 Bean。
     *
     * @return MinIO对象
     */
    @Bean
    public MinioClient minioClient() {

        MinioClient minioClient =
                MinioClient.builder()
                        .endpoint(endpoint)
                        .credentials(accessKey, secretKey)
                        .build();
        return minioClient;
    }
}