package com.th.common.security.utils;

import com.th.common.core.exception.AuthException;
import com.th.common.core.utils.JsonUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtUtilTest {

    private static final String SECRET = "0123456789abcdef";

    @BeforeEach
    void setUp() {
        new JsonUtil(new ObjectMapper());
    }

    @Test
    void verifyReturnsClaimsForValidToken() {
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("userId", 1001L);
        claims.put("sid", "session-1");

        Map<String, Object> verified = JwtUtil.verify(JwtUtil.issue(claims, 60, SECRET), SECRET);

        assertEquals(1001L, ((Number) verified.get("userId")).longValue());
        assertEquals("session-1", verified.get("sid"));
        assertEquals(60L, Math.round(JwtUtil.expiresInSeconds(verified)));
    }

    @Test
    void signIsCaseSensitive() {
        String token = JwtUtil.issue(Map.of("userId", 1001L), 60, SECRET);
        int lastDot = token.lastIndexOf('.');
        String tampered = token.substring(0, lastDot + 1) + token.substring(lastDot + 1).toUpperCase();

        assertThrows(AuthException.class, () -> JwtUtil.verify(tampered, SECRET));
    }

    @Test
    void eachTokenHasUniqueJti() {
        Map<String, Object> claims = Map.of("userId", 1001L);
        Map<String, Object> first = JwtUtil.verify(JwtUtil.issue(claims, 60, SECRET), SECRET);
        Map<String, Object> second = JwtUtil.verify(JwtUtil.issue(claims, 60, SECRET), SECRET);

        assertNotEquals(JwtUtil.jti(first), JwtUtil.jti(second));
    }

    @Test
    void expiredTokenIsRejected() {
        String token = JwtUtil.issue(Map.of("userId", 1001L), -1, SECRET);

        assertThrows(AuthException.class, () -> JwtUtil.verify(token, SECRET));
    }
}
