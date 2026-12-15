package com.th.common.security.utils;

import com.th.common.core.exception.AuthException;
import com.th.common.core.utils.CryptoUtil;
import com.th.common.core.utils.JsonUtil;
import com.th.common.core.utils.StrUtil;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 轻量 JWT 工具：使用 HMAC-SHA256 签名，满足试点环境的 accessToken 签发与校验。
 */
public final class JwtUtil {

    private static final String TYPE = "JWT";
    private static final String DOT = ".";

    private JwtUtil() {
    }

    public static String issue(Map<String, Object> claims, long expiresInSeconds, String secret) {
        long now = System.currentTimeMillis() / 1000;
        Map<String, Object> payload = new LinkedHashMap<>(claims);
        payload.put("iat", now);
        payload.put("exp", now + expiresInSeconds);
        payload.put("jti", UUID.randomUUID().toString());
        String header = encode(Map.of("alg", "HS256", "typ", TYPE));
        String body = encode(payload);
        String content = header + DOT + body;
        return content + DOT + sign(content, secret);
    }

    public static Map<String, Object> verify(String token, String secret) {
        if (StrUtil.isBlank(token)) {
            throw new AuthException("令牌无效");
        }
        String[] parts = token.split("\\.", -1);
        if (parts.length != 3) {
            throw new AuthException("令牌格式错误");
        }
        String content = parts[0] + DOT + parts[1];
        byte[] expected = hexToBytes(CryptoUtil.hmacSha256Hex(content, secret));
        byte[] actual;
        try {
            actual = Base64.getUrlDecoder().decode(parts[2]);
        } catch (IllegalArgumentException e) {
            throw new AuthException("令牌签名错误");
        }
        if (!MessageDigest.isEqual(expected, actual)) {
            throw new AuthException("令牌签名错误");
        }
        Map<String, Object> claims;
        try {
            String json = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            claims = JsonUtil.toBean(json, new JsonUtil.TypeReference<>() {
            });
        } catch (Exception e) {
            throw new AuthException("令牌内容解析失败");
        }
        Object expiration = claims == null ? null : claims.get("exp");
        if (expiration == null || ((Number) expiration).longValue() <= System.currentTimeMillis() / 1000) {
            throw new AuthException("令牌已过期");
        }
        return claims;
    }

    public static String jti(Map<String, Object> claims) {
        Object value = claims.get("jti");
        return value == null ? null : String.valueOf(value);
    }

    public static long expiresInSeconds(Map<String, Object> claims) {
        Object expiration = claims.get("exp");
        return expiration == null ? 0 : ((Number) expiration).longValue() - System.currentTimeMillis() / 1000;
    }

    private static String encode(Object value) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(JsonUtil.toJsonBytes(value));
    }

    private static String sign(String content, String secret) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(hexToBytes(CryptoUtil.hmacSha256Hex(content, secret)));
    }

    private static byte[] hexToBytes(String hex) {
        int length = hex.length();
        byte[] bytes = new byte[length / 2];
        for (int index = 0; index < length; index += 2) {
            bytes[index / 2] = (byte) Integer.parseInt(hex.substring(index, index + 2), 16);
        }
        return bytes;
    }
}
