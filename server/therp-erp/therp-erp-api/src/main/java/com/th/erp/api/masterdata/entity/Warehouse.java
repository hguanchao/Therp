package com.th.erp.api.masterdata.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 配送仓和门店仓档案
 */
@Data
@TableName("md_warehouse")
@EqualsAndHashCode(callSuper = true)
public class Warehouse extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 所属公司id
     */
    private Long companyId;

    /**
     * 仓库编码
     */
    private String code;

    /**
     * 名称
     */
    private String name;

    /**
     * 仓库类型 1=配送仓 2=门店仓
     */
    private Integer warehouseType;

    /**
     * 所属门店id
     */
    private Long storeId;

    /**
     * 是否允许负库存 0=否 1=是
     */
    private Integer allowNegativeStock;

    /**
     * 状态 0=停用 1=启用
     */
    private Integer status;

    /**
     * 地址
     */
    private String address;
}
