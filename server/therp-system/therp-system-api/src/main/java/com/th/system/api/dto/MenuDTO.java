package com.th.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "菜单、页面与按钮权限")
public class MenuDTO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "父菜单id")
    private Long parentId;

    @Schema(description = "名称")
    @NotBlank(message = "菜单名称不能为空")
    private String name;

    @Schema(description = "菜单类型 0=目录 1=菜单 2=按钮")
    @NotNull(message = "菜单类型不能为空")
    private Integer type;

    @Schema(description = "菜单图标")
    private String icon;

    @Schema(description = "前端路由路径或权限标识路径")
    private String path;

    @Schema(description = "前端路由组件名称")
    private String component;

    @Schema(description = "接口权限标识")
    private String perms;

    @Schema(description = "是否显示 0=隐藏 1=显示")
    private Integer isShow;

    @Schema(description = "是否外链 0=否 1=是")
    private Integer isFrame;

    @Schema(description = "是否缓存 0=否 1=是")
    private Integer isCache;

    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;

    @Schema(description = "显示排序值")
    private Integer sort;
}
