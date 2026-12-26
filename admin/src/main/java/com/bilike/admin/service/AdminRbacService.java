package com.bilike.admin.service;

import com.bilike.admin.dto.AdminMenuDTO;
import com.bilike.admin.dto.AdminRoleDTO;
import com.bilike.admin.vo.AdminMenuVO;
import com.bilike.admin.vo.AdminRoleVO;
import com.bilike.admin.vo.AdminUserVO;
import com.bilike.model.vo.PageResultVO;

import java.util.List;

/**
 * 管理端角色、权限菜单与授权服务。
 */
public interface AdminRbacService {

    /**
     * 分页查询角色。
     *
     * @param keyword 关键字
     * @param pageNo 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResultVO<AdminRoleVO> pageRoles(String keyword, Integer pageNo, Integer pageSize);

    /**
     * 新增角色。
     *
     * @param body 角色参数
     * @return 新角色
     */
    AdminRoleVO createRole(AdminRoleDTO body);

    /**
     * 更新角色。
     *
     * @param id 角色主键
     * @param body 角色参数
     * @return 更新后的角色
     */
    AdminRoleVO updateRole(Long id, AdminRoleDTO body);

    /**
     * 删除角色。
     *
     * @param id 角色主键
     */
    void deleteRole(Long id);

    /**
     * 查询角色已授权的菜单主键。
     *
     * @param roleId 角色主键
     * @return 菜单主键列表
     */
    List<Long> getRoleMenuIds(Long roleId);

    /**
     * 为角色分配菜单权限。
     *
     * @param roleId 角色主键
     * @param menuIds 菜单主键列表
     */
    void assignRoleMenus(Long roleId, List<Long> menuIds);

    /**
     * 查询全部权限菜单。
     *
     * @return 菜单列表
     */
    List<AdminMenuVO> listMenus();

    /**
     * 新增权限菜单。
     *
     * @param body 菜单参数
     * @return 新菜单
     */
    AdminMenuVO createMenu(AdminMenuDTO body);

    /**
     * 更新权限菜单。
     *
     * @param id 菜单主键
     * @param body 菜单参数
     * @return 更新后的菜单
     */
    AdminMenuVO updateMenu(Long id, AdminMenuDTO body);

    /**
     * 删除权限菜单。
     *
     * @param id 菜单主键
     */
    void deleteMenu(Long id);

    /**
     * 为用户 VO 填充角色信息。
     *
     * @param users 用户列表
     */
    void attachUserRoles(List<AdminUserVO> users);

    /**
     * 为用户分配角色。
     *
     * @param userId 用户主键
     * @param roleIds 角色主键列表
     */
    void assignUserRoles(Long userId, List<Long> roleIds);
}
