package com.th.erp.api.replenishment.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 补货申请明细
 */
@Data
@TableName("rpl_request_line")
@EqualsAndHashCode(callSuper = true)
public class ReplenishmentRequestLine extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long requestId;

    private Integer lineNo;

    private Long productId;

    private BigDecimal currentQty;

    private BigDecimal inTransitQty;

    private BigDecimal suggestedQty;

    private BigDecimal requestQty;

    private BigDecimal approvedQty;
}
