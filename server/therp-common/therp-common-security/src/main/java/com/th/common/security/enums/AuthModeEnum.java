package com.th.common.security.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 认证模式
 */
@Getter
@AllArgsConstructor
public enum AuthModeEnum {

    UUID("uuid", "UUID 会话令牌"),
    JWT("jwt", "JWT accessToken + refreshToken");

    private final String value;
    private final String desc;

    public static AuthModeEnum of(String value) {
        return Arrays.stream(values())
                .filter(item -> item.value.equalsIgnoreCase(value == null ? "" : value.trim()))
                .findFirst()
                .orElse(UUID);
    }

    public boolean isJwt() {
        return this == JWT;
    }
}
