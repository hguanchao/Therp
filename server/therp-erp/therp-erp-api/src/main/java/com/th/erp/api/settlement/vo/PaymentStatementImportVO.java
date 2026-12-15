package com.th.erp.api.settlement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 支付对账流水导入结果
 */
@Data
@Schema(description = "支付Statement导入")
public class PaymentStatementImportVO implements Serializable {

    @Schema(description = "总数")
    private Integer total;

    @Schema(description = "imported")
    private Integer imported;

    @Schema(description = "duplicated")
    private Integer duplicated;

    @Schema(description = "methodAmounts")
    private Map<Integer, BigDecimal> methodAmounts;
}
