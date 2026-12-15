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
@Schema(description = "支付对账流水导入结果")
public class PaymentStatementImportVO implements Serializable {

    @Schema(description = "总行数")
    private Integer total;

    @Schema(description = "成功导入数")
    private Integer imported;

    @Schema(description = "重复跳过数")
    private Integer duplicated;

    @Schema(description = "各支付方式金额")
    private Map<Integer, BigDecimal> methodAmounts;
}
