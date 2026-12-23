package com.bilike.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * BiLike 管理端服务启动入口。
 */
@SpringBootApplication
@ComponentScan({"com.bilike.common", "com.bilike.admin"})
@MapperScan({"com.bilike.admin.mapper"})
public class BiLikeAdminApplication {

    /**
     * 启动 BiLike 应用。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(BiLikeAdminApplication.class, args);
    }
}