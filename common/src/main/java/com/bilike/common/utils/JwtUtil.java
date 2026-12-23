package com.bilike.common.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;

/**
 * JWT 令牌生成、解析与校验工具。
 */
@Component
public class JwtUtil {

    /**
     * JWT 令牌有效期
     */
    @Value("${jwt.ttl}")
    public Long jwtTtl;

    /**
     * JWT 签名密钥
     */
    @Value("${jwt.key}")
    public String jwtKey;

    /**
     * 生成 JWT 令牌。
     *
     * @param subject 用户主体
     * @return 字符串结果
     */
    public String createJWT(String subject) {
        return getJwtBuilder(subject, null).compact();
    }

    /**
     * 生成 JWT 令牌。
     *
     * @param subject 用户主体
     * @param ttlMillis 有效期（毫秒）
     * @return 字符串结果
     */
    public String createJWT(String subject, Long ttlMillis) {
        return getJwtBuilder(subject, ttlMillis).compact();
    }

    /**
     * 构造 JWT 构建器。
     *
     * @param subject 用户主体
     * @param ttlMillis 有效期（毫秒）
     * @return 对象
     */
    private JwtBuilder getJwtBuilder(String subject, Long ttlMillis) {
        long nowMillis = System.currentTimeMillis();
        long ttl = ttlMillis == null ? jwtTtl : ttlMillis;
        HashMap<String, Object> claims = new HashMap<>();
        claims.put("subject", subject);
        claims.put("signTime", nowMillis);
        return Jwts.builder()
                .claims(claims)
                .issuedAt(new Date(nowMillis))
                .expiration(new Date(nowMillis + ttl * 1000))
                .signWith(signingKey());
    }

    /**
     * 解析并校验 JWT 令牌。
     *
     * @param jwt JWT
     * @return Claims对象
     */
    public Claims parseJWT(String jwt) throws Exception {
        return Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(jwt)
                .getPayload();
    }

    /**
     * 获取 JWT 令牌中的用户主体。
     *
     * @param jwt JWT
     * @return 令牌主体
     */
    public Object getSubject(String jwt) throws Exception {
        return parseJWT(jwt).get("subject");
    }

    /**
     * 获取签名时间戳。
     *
     * @param jwt 待验证的 JWT 令牌
     * @return 数值结果
     */
    public Long getSignTime(String jwt) throws Exception {
        Object signTime = parseJWT(jwt).get("signTime");
        return signTime == null ? null : ((Number) signTime).longValue();
    }

    /**
     * 键。
     *
     * @return SecretKey对象
     */
    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(jwtKey.getBytes(StandardCharsets.UTF_8));
    }
}
