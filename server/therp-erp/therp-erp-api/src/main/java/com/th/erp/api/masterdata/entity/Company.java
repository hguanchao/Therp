package com.th.erp.api.masterdata.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 公司/法人
 */
@Data
@TableName("ep_company")
@EqualsAndHashCode(callSuper = true)
public class Company extends BaseEntity implements Serializable {

    /**
     * 数据id
     */
    @TableId
    private Long id;

    /**
     * 公司编码
     */
    private String code;

    /**
     * 公司名称
     */
    private String name;

    /**
     * 税号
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
