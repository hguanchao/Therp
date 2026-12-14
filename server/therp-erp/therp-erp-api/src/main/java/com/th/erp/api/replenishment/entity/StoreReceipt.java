package com.th.erp.api.replenishment.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 门店收货单
 */
@Data
@TableName("rpl_receipt")
@EqualsAndHashCode(callSuper = true)
public class StoreReceipt extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long companyId;

    private String receiptNo;

    private Long transferId;

    private Long storeId;

    private Integer status;

    private Date receiptDate;

    private String remark;

    private Long confirmedBy;

    private Date confirmedAt;

    private Integer version;
}
