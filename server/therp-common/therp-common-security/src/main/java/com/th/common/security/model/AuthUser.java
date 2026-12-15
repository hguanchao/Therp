package com.th.common.security.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * 认证用户信息类
 */
@Data
@Schema(description = "Auth用户")
public class AuthUser implements Serializable {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "租户id")
    private String tenantId;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "密码")
    private String password;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "角色id")
    private String roleId;

    @Schema(description = "超级管理员")
    private Integer isSuper;

    @Schema(description = "权限")
    private List<AuthPerm> permissions;

    @Schema(description = "全部数据")
    private Boolean dataAll;

    @Schema(description = "仅本人数据")
    private Boolean dataSelf;

    @Schema(description = "可见部门id")
    private Set<Long> dataDeptIds;

    @Schema(description = "用户所属组织节点id")
    private Set<Long> contextDeptIds;
}
