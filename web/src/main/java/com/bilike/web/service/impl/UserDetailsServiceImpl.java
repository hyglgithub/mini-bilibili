package com.bilike.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bilike.model.security.LoginUser;
import com.bilike.model.entity.User;
import com.bilike.web.mapper.MenuMapper;
import com.bilike.web.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * Spring Security 用户详情加载服务实现。
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    /**
     * 用户数据访问接口
     */
    @Autowired
    private UserMapper userMapper;
    /**
     * 注入的菜单数据访问
     */
    @Autowired
    private MenuMapper menuMapper;

    /**
     * 根据用户名加载 Spring Security 用户详情。
     *
     * @param username 用户名
     * @return 用户详情对象
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 根据用户名查询用户信息
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUserName, username).eq(User::getDelFlag, 0);
        User user = userMapper.selectOne(wrapper);

        // 查询不到数据通过异常给出提示
        if(Objects.isNull(user)){
            throw new RuntimeException("用户名或密码错误");
        }

        // 根据用户查询权限信息，添加到LoginUser中
        List<String> list = menuMapper.selectPermsByUserId(user.getId());

        // 根据用户查询权限信息，添加到LoginUser中
        return new LoginUser(user, list);
    }
}
