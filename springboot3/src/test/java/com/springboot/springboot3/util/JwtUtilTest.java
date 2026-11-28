package com.springboot.springboot3.util;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JWT 工具类单元测试：验证签发、解析与过期时间。
 */
class JwtUtilTest {

    @Test
    @DisplayName("签发的令牌可以解析出原始声明")
    void generateAndParse() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", 12);
        claims.put("username", "demo");

        String token = JwtUtil.generateJwt(claims);
        assertNotNull(token);

        Claims parsed = JwtUtil.parseToken(token);
        assertEquals("demo", parsed.get("username"));
        assertEquals(12, ((Number) parsed.get("id")).intValue());
    }

    @Test
    @DisplayName("令牌有效期为 12 小时")
    void expirationIsTwelveHours() {
        String token = JwtUtil.generateJwt(new HashMap<>());
        Claims parsed = JwtUtil.parseToken(token);
        Date expiration = parsed.getExpiration();
        assertNotNull(expiration);
        long ttlMillis = expiration.getTime() - System.currentTimeMillis();
        // 允许 1 分钟误差
        assertTrue(ttlMillis > 11 * 60 * 60 * 1000L - 60_000L, "有效期应接近 12 小时");
        assertTrue(ttlMillis <= 12 * 60 * 60 * 1000L + 60_000L);
    }
}
