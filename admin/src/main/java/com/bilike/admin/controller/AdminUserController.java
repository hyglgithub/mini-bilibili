package com.bilike.admin.controller;

import com.bilike.admin.dto.AdminUserCreateDTO;
import com.bilike.admin.dto.AdminUserRolesDTO;
import com.bilike.admin.dto.AdminUserStatusDTO;
import com.bilike.admin.dto.AdminUserUpdateDTO;
import com.bilike.admin.service.AdminRbacService;
import com.bilike.admin.service.AdminUserService;
import com.bilike.admin.vo.AdminUserVO;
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

/**
 * 管理端用户管理接口控制器。
 */
@RestController
@Validated
@RequestMapping("/api/admin/users")
@Tag(name = "管理端用户管理")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('video:list')")
public class AdminUserController {

    /**
     * 管理端用户管理服务
     */
    private final AdminUserService adminUserService;

    /**
     * 角色与权限服务
     */
    private final AdminRbacService rbacService;

    /**
     * 分页查询用户。
     *
     * @param status 账号状态，null 表示全部
     * @param keyword 用户名或昵称关键字
     * @param pageNo 页码
     * @param pageSize 每页条数
     * @return 统一响应结果
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询用户（需 video:list 权限）")
    public Result page(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.ok(adminUserService.pageUsers(status, keyword, pageNo, pageSize));
    }

    /**
     * 启用或停用用户。
     *
     * @param id 用户主键
     * @param body 状态参数
     * @return 统一响应结果
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "启用或停用用户（需 video:list 权限）")
    public Result updateStatus(@PathVariable Long id, @Valid @RequestBody AdminUserStatusDTO body) {
        adminUserService.updateStatus(id, body.getStatus());
        return Result.ok(null);
    }

    /**
     * 新增用户并分配角色。
     *
     * @param body 用户参数
     * @return 统一响应结果
     */
    @PostMapping("/create")
    @Operation(summary = "新增用户（需 video:list 权限）")
    public Result create(@Valid @RequestBody AdminUserCreateDTO body) {
        return Result.ok(adminUserService.createUser(body));
    }

    /**
     * 更新用户资料。
     *
     * @param id 用户主键
     * @param body 用户资料
     * @return 统一响应结果
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新用户资料（需 video:list 权限）")
    public Result update(@PathVariable Long id, @Valid @RequestBody AdminUserUpdateDTO body) {
        return Result.ok(adminUserService.updateUser(id, body));
    }

    /**
     * 删除用户。
     *
     * @param id 用户主键
     * @return 统一响应结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户（需 video:list 权限）")
    public Result delete(@PathVariable Long id) {
        adminUserService.deleteUser(id);
        return Result.ok(null);
    }

    /**
     * 分配用户角色。
     *
     * @param id 用户主键
     * @param body 角色列表
     * @return 统一响应结果
     */
    @PutMapping("/{id}/roles")
    @Operation(summary = "分配用户角色（需 video:list 权限）")
    public Result assignRoles(@PathVariable Long id, @Valid @RequestBody AdminUserRolesDTO body) {
        rbacService.assignUserRoles(id, body.getRoleIds());
        return Result.ok(null);
    }
}
