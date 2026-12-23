package com.bilike.common.exception;

import com.bilike.common.utils.Result;
import com.bilike.common.utils.WebUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import java.io.IOException;

/**
 * 未认证请求的鉴权入口处理器，返回统一响应体。
 */
@Component
public class AuthenticationEntryPointImpl implements AuthenticationEntryPoint {

    /**
     * 处理未认证访问入口。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @param authException 认证
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(Result.unauthorized("未认证"));
        WebUtils.renderString(response,json);
    }
}
