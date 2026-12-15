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
 * 组织部门（含公司和门店组织节点）
 */
@Data
@TableName(value = "sys_dept")
@EqualsAndHashCode(callSuper = true)
public class Dept extends BaseEntity implements Serializable {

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
     * 父部门id
     */
    private Long parentId;

    /**
     * 祖级部门id路径
     */
    private String ancestors;

    /**
     * 业务编码
     */
    private String code;

    /**
     * 名称
     */
    private String name;

    /**
     * 状态 0=停用 1=启用
     */
    private Integer status;

    /**
     * 显示排序值
     */
    private Integer sort;
}
