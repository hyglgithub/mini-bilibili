package com.bilike.web.controller;

import com.bilike.common.utils.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;

/**
 * 商品/用户行为位图接口（位图逻辑暂未启用，保留最小可读端点）。
 */
@RestController
@Validated
@RequestMapping("/api/v1/products")
@Tag(name = "商品行为接口")
public class ProductController {

    /**
     * 商品列表（最小实现）。
     *
     * @return 统一响应结果
     */
    @GetMapping("/list")
    @Operation(summary = "商品列表（最小实现）")
    public Result list() {
        return Result.ok(Collections.emptyList());
    }
}
