package com.th.common.security.utils;

import com.th.common.core.exception.AuthException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * JWT 工具：基于 jjwt 实现 HS256 令牌签发与校验。
 */
public final class JwtUtil {

    private JwtUtil() {
    }

    /**
     * 签发 HS256 JWT。
     *
     * @param claims            业务声明，调用方传入的 Map 不会被修改
     * @param expiresInSeconds  有效期（秒），必须大于 0
     * @param secret            签名密钥，不能为空
     * @return 签名后的 compact JWT 字符串
     */
    public static String issue(Map<String, Object> claims, long expiresInSeconds, String secret) {
        Instant now = Instant.now();
        Map<String, Object> payload = new LinkedHashMap<>(claims);
        payload.put("iat", Date.from(now));
        payload.put("exp", Date.from(now.plusSeconds(expiresInSeconds)));
        payload.put("jti", UUID.randomUUID().toString());
        return Jwts.builder()
                .claims(payload)
                .signWith(key(secret), Jwts.SIG.HS256)
                .compact();
    }

    /**
     * 校验签名与有效期，并解析声明。
     *
     * @param token  待校验的 compact JWT
     * @param secret 签名密钥，不能为空
     * @return 校验通过后的声明副本
     */
    public static Map<String, Object> verify(String token, String secret) {
        if (token == null || token.isBlank()) {
            throw new AuthException("令牌无效");
        }
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key(secret))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return new LinkedHashMap<>(claims);
        } catch (JwtException | IllegalArgumentException e) {
            throw new AuthException("令牌无效或已过期");
        }
    }

    /**
     * 读取 JWT 唯一 ID。
     *
     * @param claims 已解析的声明
     * @return jti 声明值，不存在时返回 null
     */
    public static String jti(Map<String, Object> claims) {
        Object value = claims.get("jti");
        return value == null ? null : String.valueOf(value);
    }

    /**
     * 计算 JWT 剩余有效秒数。
     *
     * @param claims 已解析的声明
     * @return 距 exp 的剩余秒数；exp 缺失或格式不合法时返回 0
     */
    public static long expiresInSeconds(Map<String, Object> claims) {
        Object expiration = claims.get("exp");
        if (expiration instanceof Date date) {
            return (date.getTime() - System.currentTimeMillis()) / 1000;
        }
        if (expiration instanceof Number number) {
            return number.longValue() - System.currentTimeMillis() / 1000;
        }
        return 0;
    }

    /**
     * 将配置密钥派生为 HS256 所需的 256 位密钥。
     *
     * @param secret 配置密钥
     * @return HMAC-SHA256 密钥
     */
    private static SecretKey key(String secret) {
        if (secret == null || secret.isBlank()) {
            throw new AuthException("JWT 密钥未配置");
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(secret.getBytes(StandardCharsets.UTF_8));
            return Keys.hmacShaKeyFor(digest);
        } catch (Exception e) {
            throw new AuthException("JWT 密钥初始化失败");
        }
    }
}
