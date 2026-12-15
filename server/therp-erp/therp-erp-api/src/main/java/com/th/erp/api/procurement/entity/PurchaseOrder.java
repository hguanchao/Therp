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
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 所属公司id
     */
    private Long companyId;

    /**
     * 采购订单号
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
     * 订单状态 1=草稿 2=已提交 3=已审批 4=部分收货 5=已完成 6=已作废
     */
    private Integer status;

    /**
     * 采购订单业务日期
     */
    private Date orderDate;

    /**
     * 预计到货日期
     */
    private Date expectedDate;

    /**
     * 备注
     */
    private String remark;

    /**
     * 提交人ID
     */
    private Long submittedBy;

    /**
     * 提交时间
     */
    private Date submittedAt;

    /**
     * 审批人ID
     */
    private Long approvedBy;

    /**
     * 审批时间
     */
    private Date approvedAt;

    /**
     * 乐观锁版本号
     */
    private Integer version;
}
