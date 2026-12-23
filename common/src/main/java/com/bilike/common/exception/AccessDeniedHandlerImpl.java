package com.bilike.common.exception;

import com.bilike.common.utils.Result;
import com.bilike.common.utils.WebUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 权限不足时的访问拒绝处理器，返回统一响应体。
 */
@Component
public class AccessDeniedHandlerImpl implements AccessDeniedHandler {
    /**
     * 处理访问被拒绝事件。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @param accessDeniedException 访问
     */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {
        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(Result.forbidden("无法访问"));
        WebUtils.renderString(response,json);
    }
}
