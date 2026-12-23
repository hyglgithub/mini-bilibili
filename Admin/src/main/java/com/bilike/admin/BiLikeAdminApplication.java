package com.bilike.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan({"com.bilike.common", "com.bilike.admin"})
@MapperScan({"com.bilike.model.mapper"})
public class BiLikeAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(BiLikeAdminApplication.class, args);
    }
}