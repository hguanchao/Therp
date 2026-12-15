package com.th.common.security.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * 认证信息类
 */
@Data
@Schema(description = "AuthInfo")
public class AuthInfo implements Serializable {

    @Schema(description = "用户id")
    private Long userId;

    @Schema(description = "租户id")
    private String tenantId;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "超级管理员")
    private Integer isSuper;

    @Schema(description = "角色id")
    private String roleId;

    @Schema(description = "令牌类型")
    private String tokenType;

    @Schema(description = "令牌请求头")
    private String tokenHeader;

    @Schema(description = "令牌前缀")
    private String tokenPrefix;

    @Schema(description = "访问令牌")
    private String accessToken;

    @Schema(description = "刷新令牌")
    private String refreshToken;

    @Schema(description = "可见部门id")
    private Set<Long> dataDeptIds;

    @Schema(description = "权限")
    private List<AuthPerm> permissions;
}
