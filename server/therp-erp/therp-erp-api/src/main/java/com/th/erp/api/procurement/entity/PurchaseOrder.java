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
     * 订单单号
     */
    private String orderNo;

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
     * 订单日期
     */
    private Date orderDate;

    /**
     * 预计日期
     */
    private Date expectedDate;

    /**
     * 备注
     */
    private String remark;

    /**
     * 提交人
     */
    private Long submittedBy;

    /**
     * 提交时间
     */
    private Date submittedAt;

    /**
     * 审批人
     */
    private Long approvedBy;

    /**
     * 审批时间
     */
    private Date approvedAt;

    /**
     * 版本号
     */
    private Integer version;
}
