package com.th.erp.api.masterdata.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品档案
 */
@Data
@TableName("md_product")
@EqualsAndHashCode(callSuper = true)
public class Product extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 商品编码
     */
    private String code;

    /**
     * 名称
     */
    private String name;

    /**
     * 商品品类
     */
    private String category;

    /**
     * 商品通用名
     */
    private String genericName;

    /**
     * 商品规格
     */
    private String spec;

    /**
     * 药品剂型
     */
    private String dosageForm;

    /**
     * 生产厂家
     */
    private String manufacturer;

    /**
     * 药品批准文号
     */
    private String approvalNo;

    /**
     * 处方类型 0=其他 1=处方药 2=非处方药
     */
    private Integer prescriptionType;

    /**
     * 商品储存条件
     */
    private String storageCondition;

    /**
     * 商品基本单位
     */
    private String unit;

    /**
     * 税率百分比
     */
    private BigDecimal taxRate;

    /**
     * 是否启用批次管理 0=否 1=是
     */
    private Integer batchManaged;

    /**
     * 效期预警提前天数
     */
    private Integer expiryWarnDays;

    /**
     * 状态 0=停用 1=启用
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
