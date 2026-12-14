package com.th.erp.api.procurement.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 采购收货单
 */
@Data
@TableName("pur_receipt")
@EqualsAndHashCode(callSuper = true)
public class PurchaseReceipt extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long companyId;

    private String receiptNo;

    private Long orderId;

    private Long supplierId;

    private Long warehouseId;

    private Integer status;

    private Date receiptDate;

    private String remark;

    private Long postedBy;

    private Date postedAt;

    private Integer version;
}
