package com.bilike.web;

import com.bilike.common.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    @Test
    void createAndParseJwtRoundTrip() throws Exception {
        JwtUtil jwtUtil = new JwtUtil();
        jwtUtil.jwtKey = "bilike-test-secret-key";
        jwtUtil.jwtTtl = 3600L;

        String token = jwtUtil.createJWT("1");
        Claims claims = jwtUtil.parseJWT(token);

        assertEquals("1", jwtUtil.getSubject(token));
        assertNotNull(jwtUtil.getSignTime(token));
        assertNotNull(claims.getExpiration());
    }
}
