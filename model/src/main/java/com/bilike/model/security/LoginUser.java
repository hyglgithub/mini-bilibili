package com.bilike.model.security;

import cn.hutool.core.bean.BeanUtil;
import com.bilike.model.dto.UserDTO;
import com.bilike.model.entity.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Spring Security 登录用户主体，封装用户信息与权限集合。
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginUser implements UserDetails {

    /**
     * 用户对象
     */
    private UserDTO user;

    /**
     * 权限
     */
    private List<String> permissions;

    /**
     * 认证
     */
    @JsonIgnore
    private List<SimpleGrantedAuthority> authorities;

    /**
     * 根据用户实体与权限列表构造登录用户主体。
     *
     * @param user 用户实体
     * @param permissions 用户权限列表
     */
    public LoginUser(User user, List<String> permissions) {
        UserDTO userDTO = new UserDTO();
        BeanUtil.copyProperties(user, userDTO);
        this.user = userDTO;
        this.permissions = permissions;
    }

    /**
     * 返回当前用户的权限集合。
     *
     * @return 认证集合
     */
    @Override
    @JsonIgnore
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (authorities != null) {
            return authorities;
        }
        authorities = permissions.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
        return authorities;
    }

    /**
     * 返回登录用户密码。
     *
     * @return 字符串结果
     */
    @Override
    public String getPassword() {
        return user.getPassword();
    }

    /**
     * 返回登录用户名。
     *
     * @return 字符串结果
     */
    @Override
    public String getUsername() {
        return user.getUserName();
    }

    /**
     * 判断账号是否未过期。
     *
     * @return 是否执行成功
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * 判断账号是否未锁定。
     *
     * @return 是否执行成功
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * 判断凭证是否未过期。
     *
     * @return 是否执行成功
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * 判断账号是否启用。
     *
     * @return 是否执行成功
     */
    @Override
    public boolean isEnabled() {
        return true;
    }
}
