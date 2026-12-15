package com.th.system.api.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 角色及数据范围
 */
@Data
@TableName(value = "sys_role")
@EqualsAndHashCode(callSuper = true)
public class Role extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 租户编码
     */
    private String tenantId;

    /**
     * 角色编码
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
     * 数据范围 1=全部数据 2=自定义部门 3=本部门 4=本部门及以下 5=仅本人
     */
    private Integer dataScope;

    /**
     * 显示排序值
     */
    private Integer sort;

    /**
     * 备注
     */
    private String remark;
}
