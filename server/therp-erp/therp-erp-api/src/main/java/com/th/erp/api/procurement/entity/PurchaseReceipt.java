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

    /**
     * 数据id
     */
    @TableId
    private Long id;

    /**
     * 公司id
     */
    private Long companyId;

    /**
     * 收货单号
     */
    private String receiptNo;

    /**
     * 订单id
     */
    private Long orderId;

    /**
     * 供应商id
     */
    private Long supplierId;

    /**
     * 仓库id
     */
    private Long warehouseId;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 收货日期
     */
    private Date receiptDate;

    /**
     * 备注
     */
    private String remark;

    /**
     * 过账人
     */
    private Long postedBy;

    /**
     * 过账时间
     */
    private Date postedAt;

    /**
     * 版本号
     */
    private Integer version;
}
