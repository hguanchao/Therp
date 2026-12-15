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
 * 数据字典及字典项
 */
@Data
@TableName(value = "sys_dict")
@EqualsAndHashCode(callSuper = true)
public class Dict extends BaseEntity implements Serializable {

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
     * 父字典id
     */
    private Long parentId;

    /**
     * 字典分组编码
     */
    private String code;

    /**
     * 字典显示标签
     */
    private String label;

    /**
     * 字典项值
     */
    private String value;

    /**
     * 显示排序值
     */
    private Integer sort;

    /**
     * 状态 0=停用 1=启用
     */
    private Integer status;
}
