package com.bilike.web;

import com.bilike.common.filter.JwtAuthenticationTokenFilter;
import com.bilike.common.utils.Result;
import com.bilike.model.dto.UserDTO;
import com.bilike.model.security.LoginUser;
import com.bilike.web.controller.OssStsController;
import com.bilike.web.controller.VideoController;
import com.bilike.web.service.OssStsService;
import com.bilike.web.service.VideoService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 离线路由与认证契约测试。
 */
class ApiRouteTest {

    /**
     * 注入的 MockMvc 测试客户端
     */
    private MockMvc mvc;
    private final AtomicInteger operationCalls = new AtomicInteger();
    private final AtomicInteger imageCalls = new AtomicInteger();
    private final AtomicInteger videoCalls = new AtomicInteger();

    /**
     * 初始化测试环境。
     */
    @BeforeEach
    void setUp() {
        VideoService videoService = (VideoService) Proxy.newProxyInstance(
                VideoService.class.getClassLoader(), new Class<?>[]{VideoService.class},
                (proxy, method, args) -> {
                    if ("getMyOperation".equals(method.getName())) {
                        operationCalls.incrementAndGet();
                        assertEquals(1L, args[0]);
                        return Result.ok(Map.of("liked", false));
                    }
                    return null;
                });

        OssStsService ossStsService = (OssStsService) Proxy.newProxyInstance(
                OssStsService.class.getClassLoader(), new Class<?>[]{OssStsService.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getOssStsImage":
                            imageCalls.incrementAndGet();
                            assertEquals(1L, args[0]);
                            return Result.ok(Map.of("uploadUrl", "http://minio.local/image"));
                        case "getOssStsVideo":
                            videoCalls.incrementAndGet();
                            assertEquals(1L, args[0]);
                            assertEquals("mp4", args[1]);
                            return Result.ok(Map.of("url", "http://minio.local/video.mp4"));
                        default:
                            return null;
                    }
                });

        VideoController videoController = new VideoController();
        ReflectionTestUtils.setField(videoController, "videoService", videoService);

        OssStsController ossStsController = new OssStsController();
        ReflectionTestUtils.setField(ossStsController, "ossStsService", ossStsService);

        mvc = MockMvcBuilders.standaloneSetup(videoController, ossStsController).build();

        UserDTO user = new UserDTO();
        user.setId(1L);
        user.setUserName("admin");
        LoginUser loginUser = new LoginUser();
        loginUser.setUser(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(loginUser, null, List.of()));
    }

    /**
     * 清理测试环境。
     */
    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    /**
     * 验证规范路由可用且旧路由返回 404。
     */
    @Test
    void canonicalRouteWorksAndLegacyRoutesReturnNotFound() throws Exception {
        mvc.perform(get("/api/videos/operation/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.liked").value(false));
        mvc.perform(get("/video/operation/1")).andExpect(status().isNotFound());
        mvc.perform(get("/video/page")).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/videos/operation/1")).andExpect(status().isNotFound());

        assertEquals(1, operationCalls.get());
    }

    /**
     * 验证 OSS 凭证使用登录用户 ID。
     */
    @Test
    void ossStsUsesLoginUserIdInsteadOfAuthenticationName() throws Exception {
        mvc.perform(get("/api/sts/image?type=avatar&suffix=jpg"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.uploadUrl").value("http://minio.local/image"));
        mvc.perform(get("/oss_sts/getOssSts_image?type=avatar&suffix=jpg"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/sts/image?type=avatar&suffix=jpg"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/sts/video?suffix=mp4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.url").value("http://minio.local/video.mp4"));
        mvc.perform(get("/oss_sts/getOssSts_video?suffix=mp4"))
                .andExpect(status().isNotFound());

        assertEquals(1, imageCalls.get());
        assertEquals(1, videoCalls.get());
    }

    /**
     * 验证旧 token 请求头被忽略。
     */
    @Test
    void legacyTokenHeaderIsIgnored() throws Exception {
        SecurityContextHolder.clearContext();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/collections/list");
        request.addHeader("token", "some-jwt");
        MockFilterChain chain = new MockFilterChain();

        new JwtAuthenticationTokenFilter().doFilter(request, new MockHttpServletResponse(), chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(request, chain.getRequest());
    }
}
