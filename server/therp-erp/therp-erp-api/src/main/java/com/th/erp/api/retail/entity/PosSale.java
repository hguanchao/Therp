package com.th.erp.api.retail.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * POS 销售单
 */
@Data
@TableName("pos_sale")
@EqualsAndHashCode(callSuper = true)
public class PosSale extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long companyId;

    private Long storeId;

    private Long shiftId;

    private String saleNo;

    private String clientSaleId;

    private Integer saleType;

    private Long originalSaleId;

    private Date bizDate;

    private Integer status;

    private BigDecimal grossAmount;

    private BigDecimal discountAmount;

    private BigDecimal netAmount;

    private BigDecimal taxAmount;

    private BigDecimal costAmount;

    private Integer offlineFlag;

    private Integer syncStatus;

    private Long dailyId;

    private Integer version;
}
