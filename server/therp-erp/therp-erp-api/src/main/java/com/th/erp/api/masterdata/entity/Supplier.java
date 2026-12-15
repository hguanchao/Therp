package com.th.erp.api.masterdata.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 供应商档案
 */
@Data
@TableName("md_supplier")
@EqualsAndHashCode(callSuper = true)
public class Supplier extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 供应商编码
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
     * 联系人
     */
    private String contactName;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 账期天数
     */
    private Integer paymentDays;

    /**
     * 供应商资质有效期至
     */
    private Date qualificationExpiryDate;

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
