package com.bilike.admin.controller;

import com.bilike.admin.dto.AdminRoleDTO;
import com.bilike.admin.dto.AdminRoleMenusDTO;
import com.bilike.admin.service.AdminRbacService;
import com.bilike.admin.vo.AdminRoleVO;
import com.bilike.common.utils.Result;
import com.bilike.model.vo.PageResultVO;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理端角色与授权接口控制器。
 */
@RestController
@Validated
@RequestMapping("/api/admin/roles")
@Tag(name = "管理端角色权限")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('video:list')")
public class AdminRoleController {

    /**
     * 角色与权限服务
     */
    private final AdminRbacService rbacService;

    /**
     * 分页查询角色列表。
     *
     * @param keyword 关键字
     * @param pageNo 页码
     * @param pageSize 每页条数
     * @return 统一响应结果
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询角色（需 video:list 权限）")
    public Result page(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.ok(rbacService.pageRoles(keyword, pageNo, pageSize));
    }

    /**
     * 新增角色。
     *
     * @param body 角色参数
     * @return 统一响应结果
     */
    @PostMapping("/create")
    @Operation(summary = "新增角色（需 video:list 权限）")
    public Result create(@Valid @RequestBody AdminRoleDTO body) {
        return Result.ok(rbacService.createRole(body));
    }

    /**
     * 编辑角色。
     *
     * @param id 角色主键
     * @param body 角色参数
     * @return 统一响应结果
     */
    @PutMapping("/{id}")
    @Operation(summary = "编辑角色（需 video:list 权限）")
    public Result update(@PathVariable Long id, @Valid @RequestBody AdminRoleDTO body) {
        return Result.ok(rbacService.updateRole(id, body));
    }

    /**
     * 删除角色。
     *
     * @param id 角色主键
     * @return 统一响应结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色（需 video:list 权限）")
    public Result delete(@PathVariable Long id) {
        rbacService.deleteRole(id);
        return Result.ok(null);
    }

    /**
     * 查询角色已授权的菜单主键。
     *
     * @param id 角色主键
     * @return 统一响应结果
     */
    @GetMapping("/{id}/menus")
    @Operation(summary = "查询角色菜单授权（需 video:list 权限）")
    public Result menus(@PathVariable Long id) {
        return Result.ok(rbacService.getRoleMenuIds(id));
    }

    /**
     * 为角色分配菜单权限。
     *
     * @param id 角色主键
     * @param body 菜单主键列表
     * @return 统一响应结果
     */
    @PutMapping("/{id}/menus")
    @Operation(summary = "分配角色菜单权限（需 video:list 权限）")
    public Result assignMenus(@PathVariable Long id, @Valid @RequestBody AdminRoleMenusDTO body) {
        rbacService.assignRoleMenus(id, body.getMenuIds());
        return Result.ok(null);
    }
}
