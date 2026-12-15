package com.th.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "菜单")
public class MenuDTO {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "父级id")
    private Long parentId;

    @Schema(description = "菜单名称")
    @NotBlank(message = "菜单名称不能为空")
    private String name;

    @Schema(description = "菜单类型 0=目录 1=菜单 2=按钮")
    @NotNull(message = "菜单类型不能为空")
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

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;
}