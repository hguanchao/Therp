package com.th.system.api.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 行政区域
 */
@Data
@TableName(value = "sys_region")
@EqualsAndHashCode(callSuper = true)
public class Region extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 父区域id
     */
    private Long parentId;

    /**
     * 业务编码
     */
    private String code;

    /**
     * 名称
     */
    private String name;

    /**
     * 显示排序值
     */
    private Integer sort;

    /**
     * 状态 0=停用 1=启用
     */
    private Integer status;
}
