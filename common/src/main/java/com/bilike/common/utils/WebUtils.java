package com.bilike.common.utils;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Web 请求上下文工具。
 */
public class WebUtils {
    /**
     * 渲染模板字符串。
     *
     * @param response HTTP 响应对象
     * @param string string 参数
     */
    public static void renderString(HttpServletResponse response, String string) throws IOException {
            response.setStatus(200);
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            response.getWriter().print(string);
    }
}
