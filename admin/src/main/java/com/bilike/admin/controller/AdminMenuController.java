package com.bilike.admin.controller;

import com.bilike.admin.dto.AdminMenuDTO;
import com.bilike.admin.service.AdminRbacService;
import com.bilike.admin.vo.AdminMenuVO;
import com.bilike.common.utils.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端权限菜单接口控制器。
 */
@RestController
@Validated
@RequestMapping("/api/admin/menus")
@Tag(name = "管理端权限菜单")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('video:list')")
public class AdminMenuController {

    /**
     * 角色与权限服务
     */
    private final AdminRbacService rbacService;

    /**
     * 查询全部权限菜单。
     *
     * @return 统一响应结果
     */
    @GetMapping("/list")
    @Operation(summary = "查询全部权限菜单（需 video:list 权限）")
    public Result list() {
        return Result.ok(rbacService.listMenus());
    }

    /**
     * 新增权限菜单。
     *
     * @param body 菜单参数
     * @return 统一响应结果
     */
    @PostMapping("/create")
    @Operation(summary = "新增权限菜单（需 video:list 权限）")
    public Result create(@Valid @RequestBody AdminMenuDTO body) {
        return Result.ok(rbacService.createMenu(body));
    }

    /**
     * 编辑权限菜单。
     *
     * @param id 菜单主键
     * @param body 菜单参数
     * @return 统一响应结果
     */
    @PutMapping("/{id}")
    @Operation(summary = "编辑权限菜单（需 video:list 权限）")
    public Result update(@PathVariable Long id, @Valid @RequestBody AdminMenuDTO body) {
        return Result.ok(rbacService.updateMenu(id, body));
    }

    /**
     * 删除权限菜单。
     *
     * @param id 菜单主键
     * @return 统一响应结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除权限菜单（需 video:list 权限）")
    public Result delete(@PathVariable Long id) {
        rbacService.deleteMenu(id);
        return Result.ok(null);
    }
}
