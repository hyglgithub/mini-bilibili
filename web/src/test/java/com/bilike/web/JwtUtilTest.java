package com.bilike.web;

import com.bilike.common.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JWT 工具类单元测试。
 */
class JwtUtilTest {

    /**
     * 验证 JWT 生成与解析往返一致。
     */
    @Test
    void createAndParseJwtRoundTrip() throws Exception {
        JwtUtil jwtUtil = new JwtUtil();
        jwtUtil.jwtKey = "bilike-test-secret-key-0123456789abcdef";
        jwtUtil.jwtTtl = 3600L;

        String token = jwtUtil.createJWT("1");
        Claims claims = jwtUtil.parseJWT(token);

        assertEquals("1", jwtUtil.getSubject(token));
        assertNotNull(jwtUtil.getSignTime(token));
        assertNotNull(claims.getExpiration());
    }
}
