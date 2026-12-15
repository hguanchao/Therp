package com.th.erp.api.masterdata.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 公司档案
 */
@Data
@TableName("ep_company")
@EqualsAndHashCode(callSuper = true)
public class Company extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 公司编码
     */
    private String code;

    /**
     * 名称
     */
    private String name;

    /**
     * 纳税人识别号
     */
    private String taxNo;

    /**
     * 状态 0=停用 1=启用
     */
    private Integer status;

    /**
     * 地址
     */
    private String address;

    /**
     * 备注
     */
    private String remark;
}
