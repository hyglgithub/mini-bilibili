package com.bilike.common.config;

import com.bilike.model.dto.UserDTO;
import com.bilike.model.entity.LoginUser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * 本地开发安全配置，注入测试用户并放行本地调试路径。
 */
@Configuration
@Profile("local")
public class LocalSecurityConfig {

    /**
     * 构造认证管理器 Bean。
     *
     * @param config 配置
     * @return 认证对象
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * 构造 BCrypt 密码编码器 Bean。
     *
     * @return 验证码对象
     */
    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 构造本地开发用的安全过滤器链。
     *
     * @param http http 参数
     * @return SecurityFilterChain对象
     */
    @Bean
    public SecurityFilterChain localFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll())
                .csrf(AbstractHttpConfigurer::disable)
                .addFilterBefore(new TestUserFilter(), org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /**
     * /** 注入测试用户到 SecurityContext，避免 UserDTOHolder 取空。
     */
    static class TestUserFilter extends OncePerRequestFilter {
        /**
         * 执行请求过滤与 JWT 认证。
         *
         * @param request HTTP 请求对象
         * @param response HTTP 响应对象
         * @param chain 过滤器链
         */
        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
                throws ServletException, IOException {
            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDTO userDTO = new UserDTO();
                userDTO.setId(1L);
                userDTO.setUserName("admin");
                userDTO.setNickName("本地测试用户");
                LoginUser loginUser = new LoginUser();
                loginUser.setUser(userDTO);
                loginUser.setPermissions(List.of());
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
            chain.doFilter(request, response);
        }
    }
}
