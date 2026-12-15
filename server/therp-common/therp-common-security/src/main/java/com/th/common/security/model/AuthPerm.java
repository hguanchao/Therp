package com.th.common.security.model;

import com.th.common.core.model.node.TreeNode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 认证用户权限
 *
 * <p>登录后随认证信息下发，供前端渲染菜单与按钮级权限标识。
 * 放在公共模块是为了让认证信息不反向依赖业务服务的视图对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "AuthPerm")
public class AuthPerm extends TreeNode<AuthPerm> {

    @Schema(description = "名称")
    private String name;

    @Schema(description = "类型")
    private Integer type;

    @Schema(description = "icon")
    private String icon;

    @Schema(description = "path")
    private String path;

    @Schema(description = "component")
    private String component;

    @Schema(description = "perms")
    private String perms;

    @Schema(description = "isShow")
    private Integer isShow;

    @Schema(description = "isFrame")
    private Integer isFrame;

    @Schema(description = "isCache")
    private Integer isCache;

    @Schema(description = "排序")
    private Integer sort;
}
