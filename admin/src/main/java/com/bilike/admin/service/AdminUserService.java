package com.bilike.admin.service;

import com.bilike.admin.dto.AdminUserCreateDTO;
import com.bilike.admin.dto.AdminUserUpdateDTO;
import com.bilike.admin.vo.AdminUserVO;
import com.bilike.model.vo.PageResultVO;

/**
 * 管理端用户管理服务接口。
 */
public interface AdminUserService {

    /**
     * 分页查询用户列表。
     *
     * @param status 账号状态，null 表示全部
     * @param keyword 用户名或昵称关键字
     * @param pageNo 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResultVO<AdminUserVO> pageUsers(String status, String keyword, Integer pageNo, Integer pageSize);

    /**
     * 更新用户账号状态。
     *
     * @param id 用户主键
     * @param status 目标状态
     */
    void updateStatus(Long id, String status);

    /**
     * 新增用户并分配角色。
     *
     * @param body 用户参数
     * @return 新用户
     */
    AdminUserVO createUser(AdminUserCreateDTO body);

    /**
     * 更新用户资料。
     *
     * @param id 用户主键
     * @param body 用户资料
     * @return 更新后的用户
     */
    AdminUserVO updateUser(Long id, AdminUserUpdateDTO body);

    /**
     * 删除用户。
     *
     * @param id 用户主键
     */
    void deleteUser(Long id);
}
