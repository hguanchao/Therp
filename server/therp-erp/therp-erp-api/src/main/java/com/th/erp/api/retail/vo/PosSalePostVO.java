package com.th.erp.api.retail.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

import java.math.BigDecimal;

/**
 * POS 销售提交结果
 */
@Data
@Schema(description = "POS 销售过账结果")
public class PosSalePostVO {

    @Schema(description = "销售单id")
    private Long saleId;
    @Schema(description = "销售单号")
    private String saleNo;
    @Schema(description = "单据状态")
    private Integer status;
    @Schema(description = "同步状态")
    private Integer syncStatus;
    @Schema(description = "含税金额")
    private BigDecimal grossAmount;
    @Schema(description = "净额")
    private BigDecimal netAmount;
    @Schema(description = "税额")
    private BigDecimal taxAmount;
    @Schema(description = "成本金额")
    private BigDecimal costAmount;
}
