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
 * 系统参数配置
 */
@Data
@TableName(value = "sys_config")
@EqualsAndHashCode(callSuper = true)
public class Config extends BaseEntity implements Serializable {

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
     * 名称
     */
    private String name;

    /**
     * 参数键名
     */
    private String code;

    /**
     * 参数值
     */
    private String value;

    /**
     * 是否系统内置参数 0=否 1=是
     */
    private Integer isInternal;
}
