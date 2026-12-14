package com.th.erp.api.procurement.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 采购订单
 */
@Data
@TableName("pur_order")
@EqualsAndHashCode(callSuper = true)
public class PurchaseOrder extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long companyId;

    private String orderNo;

    private Long supplierId;

    private Long warehouseId;

    private Integer status;

    private Date orderDate;

    private Date expectedDate;

    private String remark;

    private Long submittedBy;

    private Date submittedAt;

    private Long approvedBy;

    private Date approvedAt;

    private Integer version;
}
