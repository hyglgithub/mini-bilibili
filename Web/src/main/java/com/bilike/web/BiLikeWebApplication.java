package com.bilike.web;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@SpringBootConfiguration
@EnableAspectJAutoProxy(exposeProxy = true) //用来暴露代理对象
@EnableScheduling
@EnableAsync
@ComponentScan(
        {"com.bilike.common", "com.bilike.web"})
@MapperScan({"com.bilike.web.mapper", "com.bilike.model.mapper", "com.bilike.common.mapper"})
public class BiLikeWebApplication {
    public static void main(String[] args) {
        SpringApplication.run(BiLikeWebApplication.class, args);
    }
}