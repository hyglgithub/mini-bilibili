package com.bilike.common.filter;


import com.bilike.common.utils.JwtUtil;
import com.bilike.common.utils.RedisCache;
import com.bilike.model.constant.RedisConstants;
import com.bilike.model.security.LoginUser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * JWT 认证过滤器，从 Authorization 请求头解析并装载登录用户。
 */
@Component
@Profile("!local") // local 全放行，不注册 JWT 过滤器
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter {

    /**
     * 注入的 Redis 缓存工具
     */
    @Autowired
    private RedisCache redisCache;
    /**
     * 注入的 JWT 工具类
     */
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 执行请求过滤与 JWT 认证。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @param filterChain filterChain 参数
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // 仅接受 Authorization: Bearer <JWT>
        String authorization = request.getHeader("Authorization");
        String token = (StringUtils.hasText(authorization) && authorization.startsWith("Bearer "))
                ? authorization.substring(7).trim()
                : null;
        // token 为空直接放行，由 Security 链决定匿名访问或 401
        if (!StringUtils.hasText(token)) {
            // 不携带token放行
            filterChain.doFilter(request,response);
            return;
        }

        // 解析token
        String userId;
        Integer signTime;
        try {
            userId = (String) jwtUtil.getSubject(token);
        } catch (Exception e) {
            throw new RuntimeException("token非法");
        }
        // 从redis中获取用户信息
        String redisKey = "login:"+ userId;
        LoginUser loginUser = redisCache.getCacheObject(redisKey);
        // 刷新token有效期
        redisCache.expire(redisKey, RedisConstants.LOGIN_USER_TTL, TimeUnit.MINUTES);
        if(Objects.isNull(loginUser)){
            throw new RuntimeException("用户未登录");
        }

        // 存入SecurityContextHolder
        // 获取权限信息封装到Authentication中
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(loginUser,null, loginUser.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        // 放行
        filterChain.doFilter(request,response);
    }
}
