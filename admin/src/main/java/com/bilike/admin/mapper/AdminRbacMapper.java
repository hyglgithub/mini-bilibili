package com.bilike.admin.mapper;

import com.bilike.admin.vo.AdminMenuVO;
import com.bilike.admin.vo.AdminRoleVO;
import com.bilike.admin.vo.AdminUserRoleVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 管理端 RBAC（用户角色、角色菜单、权限菜单）数据访问接口。
 */
@Mapper
public interface AdminRbacMapper {

    /**
     * 分页查询角色列表。
     *
     * @param keyword 名称或标识关键字
     * @param pageSize 每页条数
     * @param offset 偏移量
     * @return 角色列表
     */
    @Select("""
            <script>
            SELECT r.id, r.name, r.role_key, r.status, r.remark,
                   (SELECT COUNT(*) FROM auth_role_menu rm WHERE rm.role_id = r.id) AS menu_count,
                   TO_CHAR(r.create_time, 'YYYY-MM-DD HH24:MI:SS') AS create_time
            FROM auth_role r
            WHERE r.del_flag = 0
            <if test="keyword != null">AND (r.name ILIKE '%' || #{keyword} || '%' OR r.role_key ILIKE '%' || #{keyword} || '%')</if>
            ORDER BY r.id ASC
            LIMIT #{pageSize} OFFSET #{offset}
            </script>
            """)
    List<AdminRoleVO> selectRoles(@Param("keyword") String keyword, @Param("pageSize") int pageSize, @Param("offset") int offset);

    /**
     * 统计角色总数。
     *
     * @param keyword 名称或标识关键字
     * @return 总数
     */
    @Select("""
            <script>
            SELECT COUNT(*) FROM auth_role r
            WHERE r.del_flag = 0
            <if test="keyword != null">AND (r.name ILIKE '%' || #{keyword} || '%' OR r.role_key ILIKE '%' || #{keyword} || '%')</if>
            </script>
            """)
    long countRoles(@Param("keyword") String keyword);

    /**
     * 按主键查询角色。
     *
     * @param id 角色主键
     * @return 角色
     */
    @Select("""
            SELECT id, name, role_key, status, remark FROM auth_role
            WHERE id = #{id} AND del_flag = 0
            """)
    AdminRoleVO selectRoleById(@Param("id") Long id);

    /**
     * 按角色标识查询角色。
     *
     * @param roleKey 角色标识
     * @return 角色
     */
    @Select("""
            SELECT id, name, role_key, status, remark FROM auth_role
            WHERE role_key = #{roleKey} AND del_flag = 0
            """)
    AdminRoleVO selectRoleByKey(@Param("roleKey") String roleKey);

    /**
     * 新增角色。
     *
     * @param name 角色名称
     * @param roleKey 角色标识
     * @param status 状态
     * @param remark 备注
     * @return 影响行数
     */
    @Insert("""
            INSERT INTO auth_role (name, role_key, status, remark, del_flag, create_time)
            VALUES (#{name}, #{roleKey}, #{status}, #{remark}, 0, CURRENT_TIMESTAMP)
            """)
    int insertRole(@Param("name") String name, @Param("roleKey") String roleKey,
                   @Param("status") String status, @Param("remark") String remark);

    /**
     * 更新角色信息。
     *
     * @param id 角色主键
     * @param name 角色名称
     * @param roleKey 角色标识
     * @param status 状态
     * @param remark 备注
     * @return 影响行数
     */
    @Update("""
            UPDATE auth_role SET name = #{name}, role_key = #{roleKey}, status = #{status},
                                 remark = #{remark}, update_time = CURRENT_TIMESTAMP
            WHERE id = #{id} AND del_flag = 0
            """)
    int updateRole(@Param("id") Long id, @Param("name") String name, @Param("roleKey") String roleKey,
                   @Param("status") String status, @Param("remark") String remark);

    /**
     * 逻辑删除角色并清理授权关联。
     *
     * @param id 角色主键
     * @return 影响行数
     */
    @Update("UPDATE auth_role SET del_flag = 1, update_time = CURRENT_TIMESTAMP WHERE id = #{id} AND del_flag = 0")
    int deleteRole(@Param("id") Long id);

    /**
     * 查询全部权限菜单。
     *
     * @return 菜单列表
     */
    @Select("""
            SELECT id, menu_name, path, component, visible, status, perms, icon, remark,
                   TO_CHAR(create_time, 'YYYY-MM-DD HH24:MI:SS') AS create_time
            FROM auth_menu
            WHERE del_flag = 0
            ORDER BY id ASC
            """)
    List<AdminMenuVO> selectMenus();

    /**
     * 按主键查询菜单。
     *
     * @param id 菜单主键
     * @return 菜单
     */
    @Select("""
            SELECT id, menu_name, path, component, visible, status, perms, icon, remark
            FROM auth_menu WHERE id = #{id} AND del_flag = 0
            """)
    AdminMenuVO selectMenuById(@Param("id") Long id);

    /**
     * 新增权限菜单。
     *
     * @param menuName 菜单名称
     * @param path 路径
     * @param component 组件
     * @param visible 是否可见
     * @param status 状态
     * @param perms 权限标识
     * @param icon 图标
     * @param remark 备注
     * @return 影响行数
     */
    @Insert("""
            INSERT INTO auth_menu (menu_name, path, component, visible, status, perms, icon, remark, del_flag, create_time)
            VALUES (#{menuName}, #{path}, #{component}, #{visible}, #{status}, #{perms}, #{icon}, #{remark}, 0, CURRENT_TIMESTAMP)
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertMenu(AdminMenuVO menu);

    /**
     * 更新权限菜单。
     *
     * @param id 菜单主键
     * @param menuName 菜单名称
     * @param path 路径
     * @param component 组件
     * @param visible 是否可见
     * @param status 状态
     * @param perms 权限标识
     * @param icon 图标
     * @param remark 备注
     * @return 影响行数
     */
    @Update("""
            UPDATE auth_menu SET menu_name = #{menuName}, path = #{path}, component = #{component},
                                 visible = #{visible}, status = #{status}, perms = #{perms},
                                 icon = #{icon}, remark = #{remark}, update_time = CURRENT_TIMESTAMP
            WHERE id = #{id} AND del_flag = 0
            """)
    int updateMenu(@Param("id") Long id, @Param("menuName") String menuName, @Param("path") String path,
                   @Param("component") String component, @Param("visible") String visible,
                   @Param("status") String status, @Param("perms") String perms,
                   @Param("icon") String icon, @Param("remark") String remark);

    /**
     * 逻辑删除权限菜单。
     *
     * @param id 菜单主键
     * @return 影响行数
     */
    @Update("UPDATE auth_menu SET del_flag = 1, update_time = CURRENT_TIMESTAMP WHERE id = #{id} AND del_flag = 0")
    int deleteMenu(@Param("id") Long id);

    /**
     * 查询角色已授权的菜单主键。
     *
     * @param roleId 角色主键
     * @return 菜单主键列表
     */
    @Select("SELECT menu_id FROM auth_role_menu WHERE role_id = #{roleId} ORDER BY menu_id")
    List<Long> selectRoleMenuIds(@Param("roleId") Long roleId);

    /**
     * 清除角色菜单授权。
     *
     * @param roleId 角色主键
     * @return 影响行数
     */
    @Delete("DELETE FROM auth_role_menu WHERE role_id = #{roleId}")
    int clearRoleMenus(@Param("roleId") Long roleId);

    /**
     * 清除指定菜单的全部角色授权。
     *
     * @param menuId 菜单主键
     * @return 影响行数
     */
    @Delete("DELETE FROM auth_role_menu WHERE menu_id = #{menuId}")
    int clearRoleMenusByMenuId(@Param("menuId") Long menuId);

    /**
     * 新增角色菜单授权。
     *
     * @param roleId 角色主键
     * @param menuId 菜单主键
     * @return 影响行数
     */
    @Insert("INSERT INTO auth_role_menu (role_id, menu_id) VALUES (#{roleId}, #{menuId}) ON CONFLICT DO NOTHING")
    int insertRoleMenu(@Param("roleId") Long roleId, @Param("menuId") Long menuId);

    /**
     * 清除角色的用户关联。
     *
     * @param roleId 角色主键
     * @return 影响行数
     */
    @Delete("DELETE FROM auth_user_role WHERE role_id = #{roleId}")
    int clearRoleUsers(@Param("roleId") Long roleId);

    /**
     * 查询用户已分配的角色主键。
     *
     * @param userId 用户主键
     * @return 角色主键列表
     */
    @Select("SELECT role_id FROM auth_user_role WHERE user_id = #{userId} ORDER BY role_id")
    List<Long> selectUserRoleIds(@Param("userId") Long userId);

    /**
     * 查询全部用户角色关联及角色名称。
     *
     * @return 用户角色关联列表
     */
    @Select("""
            SELECT ur.user_id, ur.role_id, COALESCE(r.name, '') AS role_name
            FROM auth_user_role ur
            LEFT JOIN auth_role r ON r.id = ur.role_id
            ORDER BY ur.user_id, ur.role_id
            """)
    List<AdminUserRoleVO> selectAllUserRoles();

    /**
     * 清除用户角色分配。
     *
     * @param userId 用户主键
     * @return 影响行数
     */
    @Delete("DELETE FROM auth_user_role WHERE user_id = #{userId}")
    int clearUserRoles(@Param("userId") Long userId);

    /**
     * 新增用户角色分配。
     *
     * @param userId 用户主键
     * @param roleId 角色主键
     * @return 影响行数
     */
    @Insert("INSERT INTO auth_user_role (user_id, role_id) VALUES (#{userId}, #{roleId}) ON CONFLICT DO NOTHING")
    int insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /**
     * 按用户名查询未删除用户主键。
     *
     * @param userName 用户名
     * @return 用户主键
     */
    @Select("SELECT id FROM auth_user WHERE user_name = #{userName} AND del_flag = 0")
    Long selectUserIdByName(@Param("userName") String userName);

    /**
     * 判断用户是否存在且未删除。
     *
     * @param id 用户主键
     * @return 数量
     */
    @Select("SELECT COUNT(*) FROM auth_user WHERE id = #{id} AND del_flag = 0")
    int countUserById(@Param("id") Long id);

    /**
     * 新增用户。
     *
     * @param userName 用户名
     * @param nickName 昵称
     * @param password BCrypt 密码
     * @param email 邮箱
     * @param phoneNumber 手机号
     * @return 影响行数
     */
    @Insert("""
            INSERT INTO auth_user (user_name, nick_name, password, status, email, phone_number, user_type, del_flag, create_time)
            VALUES (#{userName}, #{nickName}, #{password}, '0', #{email}, #{phoneNumber}, '1', 0, CURRENT_TIMESTAMP)
            """)
    int insertUser(@Param("userName") String userName, @Param("nickName") String nickName,
                   @Param("password") String password, @Param("email") String email,
                   @Param("phoneNumber") String phoneNumber);

    /**
     * 更新用户资料。
     *
     * @param id 用户主键
     * @param nickName 昵称
     * @param email 邮箱
     * @param phoneNumber 手机号
     * @return 影响行数
     */
    @Update("""
            UPDATE auth_user SET nick_name = #{nickName}, email = #{email},
                                 phone_number = #{phoneNumber}, update_time = CURRENT_TIMESTAMP
            WHERE id = #{id} AND del_flag = 0
            """)
    int updateUser(@Param("id") Long id, @Param("nickName") String nickName,
                   @Param("email") String email, @Param("phoneNumber") String phoneNumber);

    /**
     * 逻辑删除用户并清理角色关联。
     *
     * @param id 用户主键
     * @return 影响行数
     */
    @Update("UPDATE auth_user SET del_flag = 1, status = '1', update_time = CURRENT_TIMESTAMP WHERE id = #{id} AND del_flag = 0")
    int deleteUser(@Param("id") Long id);

    /**
     * 查询用户当前有效权限标识（与 web 模块 MenuMapper 同源）。
     *
     * @param userId 用户主键
     * @return 权限标识列表
     */
    @Select("""
            SELECT DISTINCT m.perms
            FROM auth_user_role ur
            LEFT JOIN auth_role r ON ur.role_id = r.id
            LEFT JOIN auth_role_menu rm ON ur.role_id = rm.role_id
            LEFT JOIN auth_menu m ON m.id = rm.menu_id
            WHERE ur.user_id = #{userId} AND r.status = '0' AND m.status = '0'
            """)
    List<String> selectPermsByUserId(@Param("userId") Long userId);

    /**
     * 查询角色关联的用户主键。
     *
     * @param roleId 角色主键
     * @return 用户主键列表
     */
    @Select("SELECT user_id FROM auth_user_role WHERE role_id = #{roleId}")
    List<Long> selectUserIdsByRole(@Param("roleId") Long roleId);

    /**
     * 查询所有启用且未删除的用户主键。
     *
     * @return 用户主键列表
     */
    @Select("SELECT id FROM auth_user WHERE del_flag = 0 AND status = '0'")
    List<Long> selectActiveUserIds();

    /**
     * 检查权限标识是否存在且启用。
     *
     * @param perms 权限标识
     * @return 菜单主键
     */
    @Select("SELECT id FROM auth_menu WHERE perms = #{perms} AND status = '0' AND del_flag = 0")
    Long selectMenuIdByPerms(@Param("perms") String perms);
}
