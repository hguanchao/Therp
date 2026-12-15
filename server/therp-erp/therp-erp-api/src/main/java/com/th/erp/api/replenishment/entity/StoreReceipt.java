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
     * 门店收货单号
     */
    private String receiptNo;

    /**
     * 调拨单id
     */
    private Long transferId;

    /**
     * 门店id
     */
    private Long storeId;

    /**
     * 收货状态 1=草稿 2=已确认 3=已取消 4=差异待审批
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
     * 确认人ID
     */
    private Long confirmedBy;

    /**
     * 确认时间
     */
    private Date confirmedAt;

    /**
     * 乐观锁版本号
     */
    private Integer version;
}
