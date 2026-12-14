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
public class PaymentStatementImportVO implements Serializable {

    @Schema(description = "文件数据行数")
    private Integer total;

    @Schema(description = "新增流水数")
    private Integer imported;

    @Schema(description = "重复跳过数")
    private Integer duplicated;

    @Schema(description = "按支付方式汇总的实际到账金额")
    private Map<Integer, BigDecimal> methodAmounts;
}
