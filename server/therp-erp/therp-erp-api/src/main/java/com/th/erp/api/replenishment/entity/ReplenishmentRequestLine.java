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

    /**
     * 数据id
     */
    @TableId
    private Long id;

    /**
     * 请求id
     */
    private Long requestId;

    /**
     * 行号
     */
    private Integer lineNo;

    /**
     * 商品id
     */
    private Long productId;

    /**
     * 当前库存
     */
    private BigDecimal currentQty;

    /**
     * 在途数量
     */
    private BigDecimal inTransitQty;

    /**
     * 建议数量
     */
    private BigDecimal suggestedQty;

    /**
     * 申请数量
     */
    private BigDecimal requestQty;

    /**
     * 审批数量
     */
    private BigDecimal approvedQty;
}
