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
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 所属公司id
     */
    private Long companyId;

    /**
     * 采购收货单号
     */
    private String receiptNo;

    /**
     * 采购订单id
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
     * 收货状态 1=草稿 2=已过账 3=已取消 4=已红冲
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
     * 过账用户id
     */
    private Long postedBy;

    /**
     * 库存和暂估凭证过账时间
     */
    private Date postedAt;

    /**
     * 乐观锁版本号
     */
    private Integer version;
}
