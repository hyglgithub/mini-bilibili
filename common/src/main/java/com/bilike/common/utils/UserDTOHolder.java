package com.bilike.common.utils;



import com.bilike.model.dto.UserDTO;
import com.bilike.model.security.LoginUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 基于 ThreadLocal 的当前登录用户上下文持有者。
 */
public class UserDTOHolder {
    /**
     * 获取当前登录用户数据传输对象。
     *
     * @return 当前登录用户信息
     */
    public static UserDTO getUserDTO(){
        // 获取用户id
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        UserDTO userDTO = loginUser.getUser();
        return userDTO;
    }
}
