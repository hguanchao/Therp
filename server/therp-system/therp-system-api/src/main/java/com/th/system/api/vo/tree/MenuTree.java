package com.th.system.api.vo.tree;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.model.node.TreeNode;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = true)
public class MenuTree extends TreeNode<MenuTree> {

    @Schema(description = "租户编码")
    private String tenantId;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "菜单类型 0=目录 1=菜单 2=按钮")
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

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}
