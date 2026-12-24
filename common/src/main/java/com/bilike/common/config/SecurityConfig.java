package com.bilike.common.config;

import com.bilike.common.filter.JwtAuthenticationTokenFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * 生产安全配置，定义过滤器链、认证入口与权限规则。
 */
@Configuration
@Profile("!local") // local profile 使用 LocalSecurityConfig 全放行
@EnableWebSecurity // 开启网络安全注解
@RequiredArgsConstructor
@EnableMethodSecurity(securedEnabled = true)
public class SecurityConfig {

    /**
     * 访问
     */
    @Autowired
    private AccessDeniedHandler accessDeniedHandler;
    /**
     * 注入的authenticationEntryPoint
     */
    @Autowired
    private AuthenticationEntryPoint authenticationEntryPoint;
    /**
     * 注入的JWTAuthentication令牌过滤器
     */
    @Autowired
    private JwtAuthenticationTokenFilter jwtAuthenticationTokenFilter;

    // 创建BCryptPasswordEncoder注入容器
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
     * 构造认证管理器 Bean。
     *
     * @param authenticationConfiguration 认证
     * @return 认证对象
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    // 配置安全过滤器链
    /**
     * 构造生产安全过滤器链。
     *
     * @param http http 参数
     * @return SecurityFilterChain对象
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // 配置请求授权规则
        http
                .authorizeHttpRequests((authorize) -> authorize
                        // 认证接口允许匿名访问
                        .requestMatchers("/api/auth/**").permitAll()
                        // 静态首页、健康检查与 API 文档允许匿名访问
                        .requestMatchers("/", "/index.html", "/api/hello", "/swagger-ui/**", "/v3/api-docs/**", "/swagger-resources/**", "/webjars/**", "/doc.html").permitAll()
                        // 视频流供 <video> 标签匿名播放（无法携带 Authorization 头）
                        .requestMatchers("/api/media/stream/**").permitAll()
                        // 登出接口要验证
                        .requestMatchers("/api/auth/logout").authenticated()
                        // 其他所有请求都需要认证
                        .anyRequest().authenticated()
                )
                // 配置异常处理
                .exceptionHandling((exceptions) ->
                        exceptions
                                // 设置未通过身份验证时的入口点
                                .authenticationEntryPoint(authenticationEntryPoint)
                                // 设置拒绝访问时的处理器
                                .accessDeniedHandler(accessDeniedHandler)
                )
                // 配置会话管理策略
                .sessionManagement((session) ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                // 在UsernamePasswordAuthenticationFilter之前添加一个过滤器来处理令牌身份验证
                .addFilterBefore(jwtAuthenticationTokenFilter, UsernamePasswordAuthenticationFilter.class);

        // 禁用CSRF保护
        http.csrf(AbstractHttpConfigurer::disable);

        // 返回构建好的安全过滤器链
        return http.build();
    }
}
