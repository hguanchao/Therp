package com.th.erp.api.masterdata.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 门店商品调价申请
 */
@Data
@TableName("md_price_change")
@EqualsAndHashCode(callSuper = true)
public class PriceChange extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long companyId;

    private Long storeId;

    private Long storeProductId;

    private Long productId;

    private BigDecimal oldPrice;

    private BigDecimal newPrice;

    private Date effectiveTime;

    private Integer status;

    private String reason;

    private Long appliedBy;

    private Long approvedBy;

    private Date approvedAt;
}
