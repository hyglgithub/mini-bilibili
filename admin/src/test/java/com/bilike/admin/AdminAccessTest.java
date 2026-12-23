package com.bilike.admin;

import com.bilike.admin.controller.AdminStatsController;
import com.bilike.admin.service.AdminStatsService;
import com.bilike.common.utils.Result;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 管理端接口权限契约测试。
 */
class AdminAccessTest {

    /**
     * Config 组件。
     */
    @Configuration
    @EnableMethodSecurity
    static class Config {
        /**
         * 构造管理端统计服务测试实例。
         *
         * @return 管理端对象
         */
        @Bean
        AdminStatsService adminStatsService() {
            return () -> Map.of("users", 1L, "videos", 10L, "comments", 20L, "collections", 0L);
        }

        /**
         * 构造管理端统计控制器测试实例。
         *
         * @param service service 参数
         * @return 管理端对象
         */
        @Bean
        AdminStatsController adminStatsController(AdminStatsService service) {
            return new AdminStatsController(service);
        }
    }

    /**
     * 清理 Spring Security 安全上下文。
     */
    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    /**
     * 验证管理员权限可访问总览接口。
     */
    @Test
    void adminPermissionCanAccessOverview() {
        try (var ctx = new AnnotationConfigApplicationContext(Config.class)) {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("admin", null,
                            List.of(new SimpleGrantedAuthority("video:list"))));
            Result result = ctx.getBean(AdminStatsController.class).overview();
            assertEquals(200L, result.getCode());
            assertEquals(10L, ((Map<?, ?>) result.getData()).get("videos"));
        }
    }

    /**
     * 验证无权限用户访问被拒绝。
     */
    @Test
    void userWithoutPermissionIsDenied() {
        try (var ctx = new AnnotationConfigApplicationContext(Config.class)) {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("viewer", null, List.of()));
            assertThrows(AccessDeniedException.class,
                    () -> ctx.getBean(AdminStatsController.class).overview());
        }
    }
}
