package com.bilike.admin.service.impl;

import com.bilike.admin.dto.AdminMenuDTO;
import com.bilike.admin.dto.AdminRoleDTO;
import com.bilike.admin.mapper.AdminRbacMapper;
import com.bilike.admin.service.AdminRbacService;
import com.bilike.admin.vo.AdminMenuVO;
import com.bilike.admin.vo.AdminRoleVO;
import com.bilike.admin.vo.AdminUserRoleVO;
import com.bilike.admin.vo.AdminUserVO;
import com.bilike.common.exception.BiLikeException;
import com.bilike.common.utils.RedisCache;
import com.bilike.model.constant.RedisConstants;
import com.bilike.model.security.LoginUser;
import com.bilike.model.vo.PageResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 管理端角色、权限菜单与授权服务实现。
 */
@Service
@RequiredArgsConstructor
public class AdminRbacServiceImpl implements AdminRbacService {

    /**
     * RBAC 数据访问接口
     */
    private final AdminRbacMapper rbacMapper;

    /**
     * Redis 登录态缓存（与 web 模块共享）
     */
    private final RedisCache redisCache;

    @Override
    public PageResultVO<AdminRoleVO> pageRoles(String keyword, Integer pageNo, Integer pageSize) {
        int page = pageNo == null || pageNo < 1 ? 1 : pageNo;
        int size = pageSize == null || pageSize < 1 ? 20 : Math.min(pageSize, 100);
        String kw = keyword == null || keyword.isBlank() ? null : keyword.trim();
        List<AdminRoleVO> items = rbacMapper.selectRoles(kw, size, (page - 1) * size);
        long counts = rbacMapper.countRoles(kw);
        return new PageResultVO<>(items, counts, page, size);
    }

    @Override
    @Transactional
    public AdminRoleVO createRole(AdminRoleDTO body) {
        if (rbacMapper.selectRoleByKey(body.getRoleKey()) != null) {
            throw new BiLikeException("角色标识已存在");
        }
        if (rbacMapper.insertRole(body.getName().trim(), body.getRoleKey().trim(),
                body.getStatus(), body.getRemark()) == 0) {
            throw new BiLikeException("新增角色失败");
        }
        AdminRoleVO created = rbacMapper.selectRoleByKey(body.getRoleKey().trim());
        if (created == null) {
            throw new BiLikeException("新增角色失败");
        }
        created.setMenuCount(0);
        return created;
    }

    @Override
    @Transactional
    public AdminRoleVO updateRole(Long id, AdminRoleDTO body) {
        AdminRoleVO existing = requireRole(id);
        if ("admin".equals(existing.getRoleKey())
                && (!"admin".equals(body.getRoleKey()) || !"0".equals(body.getStatus()))) {
            throw new BiLikeException("不能修改超级管理员的角色标识或停用状态");
        }
        AdminRoleVO sameKey = rbacMapper.selectRoleByKey(body.getRoleKey().trim());
        if (sameKey != null && !Objects.equals(sameKey.getId(), id)) {
            throw new BiLikeException("角色标识已存在");
        }
        if (rbacMapper.updateRole(id, body.getName().trim(), body.getRoleKey().trim(),
                body.getStatus(), body.getRemark()) == 0) {
            throw new BiLikeException("角色不存在");
        }
        afterCommit(() -> refreshUsersByRole(id));
        return rbacMapper.selectRoleById(id);
    }

    @Override
    @Transactional
    public void deleteRole(Long id) {
        AdminRoleVO existing = requireRole(id);
        if ("admin".equals(existing.getRoleKey())) {
            throw new BiLikeException("不能删除超级管理员角色");
        }
        List<Long> affectedUserIds = rbacMapper.selectUserIdsByRole(id);
        rbacMapper.clearRoleUsers(id);
        rbacMapper.clearRoleMenus(id);
        if (rbacMapper.deleteRole(id) == 0) {
            throw new BiLikeException("角色不存在");
        }
        afterCommit(() -> affectedUserIds.forEach(this::refreshUserPermissions));
    }

    @Override
    public List<Long> getRoleMenuIds(Long roleId) {
        requireRole(roleId);
        return rbacMapper.selectRoleMenuIds(roleId);
    }

    @Override
    @Transactional
    public void assignRoleMenus(Long roleId, List<Long> menuIds) {
        AdminRoleVO role = requireRole(roleId);
        if ("admin".equals(role.getRoleKey()) && !"0".equals(role.getStatus())) {
            throw new BiLikeException("超级管理员角色必须处于启用状态");
        }
        Set<Long> valid = rbacMapper.selectMenus().stream().map(AdminMenuVO::getId).collect(Collectors.toSet());
        List<Long> target = menuIds == null ? List.of() : menuIds.stream().filter(Objects::nonNull).distinct().toList();
        for (Long menuId : target) {
            if (!valid.contains(menuId)) {
                throw new BiLikeException("菜单不存在: " + menuId);
            }
        }
        Long adminEntryMenuId = rbacMapper.selectMenuIdByPerms("video:list");
        if ("admin".equals(role.getRoleKey()) && adminEntryMenuId != null && !target.contains(adminEntryMenuId)) {
            throw new BiLikeException("超级管理员必须保留管理端访问权限");
        }
        rbacMapper.clearRoleMenus(roleId);
        for (Long menuId : target) {
            rbacMapper.insertRoleMenu(roleId, menuId);
        }
        afterCommit(() -> refreshUsersByRole(roleId));
    }

    @Override
    public List<AdminMenuVO> listMenus() {
        return rbacMapper.selectMenus();
    }

    @Override
    @Transactional
    public AdminMenuVO createMenu(AdminMenuDTO body) {
        AdminMenuVO menu = new AdminMenuVO();
        menu.setMenuName(body.getMenuName().trim());
        menu.setPath(trimToNull(body.getPath()));
        menu.setComponent(trimToNull(body.getComponent()));
        menu.setVisible(body.getVisible());
        menu.setStatus(body.getStatus());
        menu.setPerms(trimToNull(body.getPerms()));
        menu.setIcon(trimToNull(body.getIcon()));
        menu.setRemark(trimToNull(body.getRemark()));
        if (rbacMapper.insertMenu(menu) == 0 || menu.getId() == null) {
            throw new BiLikeException("新增菜单失败");
        }
        return rbacMapper.selectMenuById(menu.getId());
    }

    @Override
    @Transactional
    public AdminMenuVO updateMenu(Long id, AdminMenuDTO body) {
        AdminMenuVO existing = requireMenu(id);
        if ("video:list".equals(existing.getPerms()) && !"0".equals(body.getStatus())) {
            throw new BiLikeException("不能停用管理端基础权限菜单");
        }
        if (rbacMapper.updateMenu(id, body.getMenuName().trim(), trimToNull(body.getPath()),
                trimToNull(body.getComponent()), body.getVisible(), body.getStatus(),
                trimToNull(body.getPerms()), trimToNull(body.getIcon()), trimToNull(body.getRemark())) == 0) {
            throw new BiLikeException("菜单不存在");
        }
        afterCommit(this::refreshAllUserPermissions);
        return rbacMapper.selectMenuById(id);
    }

    @Override
    @Transactional
    public void deleteMenu(Long id) {
        AdminMenuVO menu = requireMenu(id);
        if ("video:list".equals(menu.getPerms())) {
            throw new BiLikeException("不能删除管理端基础权限菜单");
        }
        rbacMapper.clearRoleMenusByMenuId(id);
        if (rbacMapper.deleteMenu(id) == 0) {
            throw new BiLikeException("菜单不存在");
        }
        afterCommit(this::refreshAllUserPermissions);
    }

    @Override
    public void attachUserRoles(List<AdminUserVO> users) {
        if (users == null || users.isEmpty()) {
            return;
        }
        Map<Long, List<AdminUserRoleVO>> grouped = rbacMapper.selectAllUserRoles().stream()
                .collect(Collectors.groupingBy(AdminUserRoleVO::getUserId));
        for (AdminUserVO user : users) {
            List<AdminUserRoleVO> links = grouped.getOrDefault(user.getId(), List.of());
            user.setRoleIds(links.stream().map(AdminUserRoleVO::getRoleId).toList());
            user.setRoleNames(links.stream().map(AdminUserRoleVO::getRoleName).filter(s -> s != null && !s.isBlank()).toList());
        }
    }

    @Override
    @Transactional
    public void assignUserRoles(Long userId, List<Long> roleIds) {
        if (userId == null || userId < 1 || rbacMapper.countUserById(userId) == 0) {
            throw new BiLikeException("用户不存在");
        }
        List<Long> target = roleIds == null ? List.of() : roleIds.stream().filter(Objects::nonNull).distinct().toList();
        Set<Long> adminRoleIds = new HashSet<>();
        for (Long roleId : target) {
            AdminRoleVO role = rbacMapper.selectRoleById(roleId);
            if (role == null) {
                throw new BiLikeException("角色不存在: " + roleId);
            }
            if ("admin".equals(role.getRoleKey())) {
                adminRoleIds.add(roleId);
            }
        }
        if (userId == 1L && adminRoleIds.isEmpty()) {
            throw new BiLikeException("必须保留超级管理员角色");
        }
        rbacMapper.clearUserRoles(userId);
        for (Long roleId : target) {
            rbacMapper.insertUserRole(userId, roleId);
        }
        afterCommit(() -> refreshUserPermissions(userId));
    }

    /** 在事务提交后执行缓存刷新，避免刷新到未提交数据。 */
    private void afterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }

    /** 刷新单个用户 Redis 登录态中的权限集合，使授权变更即时生效。 */
    private void refreshUserPermissions(Long userId) {
        if (userId == null) {
            return;
        }
        try {
            String key = "login:" + userId;
            Object cached = redisCache.getCacheObject(key);
            if (!(cached instanceof LoginUser loginUser)) {
                return;
            }
            List<String> perms = rbacMapper.selectPermsByUserId(userId);
            loginUser.setPermissions(perms == null ? List.of() : perms);
            loginUser.setAuthorities(null);
            redisCache.setCacheObject(key, loginUser, RedisConstants.LOGIN_USER_TTL, TimeUnit.MINUTES);
        } catch (Exception ignored) {
            // 缓存不可用时不影响数据库事务结果
        }
    }

    private void refreshUsersByRole(Long roleId) {
        for (Long userId : rbacMapper.selectUserIdsByRole(roleId)) {
            refreshUserPermissions(userId);
        }
    }

    private void refreshAllUserPermissions() {
        for (Long userId : rbacMapper.selectActiveUserIds()) {
            refreshUserPermissions(userId);
        }
    }

    private AdminMenuVO requireMenu(Long id) {
        if (id == null || id < 1) {
            throw new BiLikeException("菜单编号不合法");
        }
        AdminMenuVO menu = rbacMapper.selectMenuById(id);
        if (menu == null) {
            throw new BiLikeException("菜单不存在");
        }
        return menu;
    }

    private AdminRoleVO requireRole(Long id) {
        if (id == null || id < 1) {
            throw new BiLikeException("角色编号不合法");
        }
        AdminRoleVO role = rbacMapper.selectRoleById(id);
        if (role == null) {
            throw new BiLikeException("角色不存在");
        }
        return role;
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
