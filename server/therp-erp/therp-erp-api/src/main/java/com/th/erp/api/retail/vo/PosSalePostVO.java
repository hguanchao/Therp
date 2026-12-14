package com.th.erp.api.retail.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * POS 销售提交结果
 */
@Data
public class PosSalePostVO {

    private Long saleId;
    private String saleNo;
    private Integer status;
    private Integer syncStatus;
    private BigDecimal grossAmount;
    private BigDecimal netAmount;
    private BigDecimal taxAmount;
    private BigDecimal costAmount;
}
