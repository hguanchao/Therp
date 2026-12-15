package com.th.system.api.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 菜单、页面与按钮权限
 */
@Data
@TableName(value = "sys_menu")
@EqualsAndHashCode(callSuper = true)
public class Menu extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 租户编码
     */
    @TableField(fill = FieldFill.INSERT)
    private String tenantId;

    /**
     * 父菜单id
     */
    private Long parentId;

    /**
     * 名称
     */
    private String name;

    /**
     * 菜单类型 0=目录 1=菜单 2=按钮
     */
    private Integer type;

    /**
     * 菜单图标
     */
    private String icon;

    /**
     * 前端路由路径或权限标识路径
     */
    private String path;

    /**
     * 前端路由组件名称
     */
    private String component;

    /**
     * 接口权限标识
     */
    private String perms;

    /**
     * 是否显示 0=隐藏 1=显示
     */
    private Integer isShow;

    /**
     * 是否外链 0=否 1=是
     */
    private Integer isFrame;

    /**
     * 是否缓存 0=否 1=是
     */
    private Integer isCache;

    /**
     * 状态 0=停用 1=启用
     */
    private Integer status;

    /**
     * 显示排序值
     */
    private Integer sort;
}
