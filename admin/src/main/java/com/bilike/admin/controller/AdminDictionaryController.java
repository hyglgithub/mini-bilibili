package com.bilike.admin.controller;

import com.bilike.admin.dto.AdminDictionaryDTO;
import com.bilike.admin.service.AdminDictionaryService;
import com.bilike.admin.vo.AdminDictionaryVO;
import com.bilike.common.utils.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理端字典维护接口控制器。
 */
@RestController
@Validated
@RequestMapping("/api/admin/dictionaries")
@Tag(name = "管理端字典维护")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('video:list')")
public class AdminDictionaryController {

    /**
     * 管理端字典维护服务
     */
    private final AdminDictionaryService adminDictionaryService;

    /**
     * 查询字典项。
     *
     * @param kind 字典类型：section/type/tag
     * @return 统一响应结果
     */
    @GetMapping("/{kind}")
    @Operation(summary = "查询字典项（需 video:list 权限）")
    public Result list(@PathVariable String kind) {
        return Result.ok(adminDictionaryService.list(kind));
    }

    /**
     * 新增字典项。
     *
     * @param kind 字典类型：section/type/tag
     * @param body 字典名称
     * @return 统一响应结果
     */
    @PostMapping("/{kind}")
    @Operation(summary = "新增字典项（需 video:list 权限）")
    public Result create(@PathVariable String kind, @Valid @RequestBody AdminDictionaryDTO body) {
        adminDictionaryService.create(kind, body.getName());
        return Result.ok(null);
    }

    /**
     * 重命名字典项。
     *
     * @param kind 字典类型：section/type/tag
     * @param id 字典主键
     * @param body 新名称
     * @return 统一响应结果
     */
    @PutMapping("/{kind}/{id}")
    @Operation(summary = "重命名字典项（需 video:list 权限）")
    public Result rename(@PathVariable String kind, @PathVariable Integer id,
                               @Valid @RequestBody AdminDictionaryDTO body) {
        adminDictionaryService.rename(kind, id, body.getName());
        return Result.ok(null);
    }
}
