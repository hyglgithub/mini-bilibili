package com.bilike.admin.service.impl;

import com.bilike.admin.dto.AdminUserCreateDTO;
import com.bilike.admin.dto.AdminUserUpdateDTO;
import com.bilike.admin.mapper.AdminManageMapper;
import com.bilike.admin.mapper.AdminRbacMapper;
import com.bilike.admin.service.AdminRbacService;
import com.bilike.admin.service.AdminUserService;
import com.bilike.admin.vo.AdminUserVO;
import com.bilike.common.exception.BiLikeException;
import com.bilike.model.vo.PageResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 管理端用户管理服务实现。
 */
@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    /**
     * 管理端数据访问接口
     */
    private final AdminManageMapper adminManageMapper;

    /**
     * RBAC 数据访问接口
     */
    private final AdminRbacMapper rbacMapper;

    /**
     * RBAC 服务
     */
    private final AdminRbacService rbacService;

    /**
     * 密码编码器
     */
    private final PasswordEncoder passwordEncoder;

    /**
     * 分页查询用户列表。
     *
     * @param status 账号状态，null 表示全部
     * @param keyword 用户名或昵称关键字
     * @param pageNo 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    @Override
    public PageResultVO<AdminUserVO> pageUsers(String status, String keyword, Integer pageNo, Integer pageSize) {
        int page = pageNo == null || pageNo < 1 ? 1 : pageNo;
        int size = pageSize == null || pageSize < 1 ? 20 : Math.min(pageSize, 100);
        String kw = keyword == null || keyword.isBlank() ? null : keyword.trim();
        String st = status == null || status.isBlank() ? null : status.trim();
        List<AdminUserVO> items = adminManageMapper.selectUsers(st, kw, size, (page - 1) * size);
        rbacService.attachUserRoles(items);
        long counts = adminManageMapper.countUsers(st, kw);
        return new PageResultVO<>(items, counts, page, size);
    }

    /**
     * 更新用户账号状态。
     *
     * @param id 用户主键
     * @param status 目标状态
     */
    @Override
    @Transactional
    public void updateStatus(Long id, String status) {
        if (id == null || id < 1 || !"0".equals(status) && !"1".equals(status)) {
            throw new BiLikeException("用户编号或状态不合法");
        }
        if (id == 1L && "1".equals(status)) {
            throw new BiLikeException("不能停用管理员账号");
        }
        if (adminManageMapper.updateUserStatus(id, status) == 0) {
            throw new BiLikeException("用户不存在");
        }
    }

    @Override
    @Transactional
    public AdminUserVO createUser(AdminUserCreateDTO body) {
        String userName = body.getUserName().trim();
        if (rbacMapper.selectUserIdByName(userName) != null) {
            throw new BiLikeException("用户名已存在");
        }
        if (rbacMapper.insertUser(userName, clean(body.getNickName()),
                passwordEncoder.encode(body.getPassword()), clean(body.getEmail()),
                clean(body.getPhoneNumber())) == 0) {
            throw new BiLikeException("新增用户失败");
        }
        Long id = rbacMapper.selectUserIdByName(userName);
        if (id == null) {
            throw new BiLikeException("新增用户失败");
        }
        rbacService.assignUserRoles(id, body.getRoleIds());
        return findUser(id);
    }

    @Override
    @Transactional
    public AdminUserVO updateUser(Long id, AdminUserUpdateDTO body) {
        requireUser(id);
        if (adminManageMapper.updateUser(id, clean(body.getNickName()),
                clean(body.getEmail()), clean(body.getPhoneNumber())) == 0) {
            throw new BiLikeException("用户不存在");
        }
        return findUser(id);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        requireUser(id);
        if (id == 1L) {
            throw new BiLikeException("不能删除超级管理员账号");
        }
        rbacMapper.clearUserRoles(id);
        if (adminManageMapper.deleteUser(id) == 0) {
            throw new BiLikeException("用户不存在");
        }
    }

    private void requireUser(Long id) {
        if (id == null || id < 1 || rbacMapper.countUserById(id) == 0) {
            throw new BiLikeException("用户不存在");
        }
    }

    private AdminUserVO findUser(Long id) {
        AdminUserVO user = adminManageMapper.selectUserById(id);
        if (user == null) {
            throw new BiLikeException("用户不存在");
        }
        rbacService.attachUserRoles(List.of(user));
        return user;
    }

    private String clean(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
