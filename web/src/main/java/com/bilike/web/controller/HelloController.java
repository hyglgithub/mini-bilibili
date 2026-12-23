package com.bilike.web.controller;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检查与示例接口控制器。
 */
@RestController
@Validated
@RequestMapping("/api/v1/")
public class HelloController {

    /**
     * 返回健康检查问候信息。
     *
     * @return 字符串结果
     */
    @GetMapping("hello")
    public String hello() {
        return "hello";
    }
}
