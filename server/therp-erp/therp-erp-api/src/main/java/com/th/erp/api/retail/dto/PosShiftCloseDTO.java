package com.th.erp.api.retail.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * POS 关班参数
 */
@Data
@Schema(description = "POS 收银班次")
public class PosShiftCloseDTO {

    @NotNull(message = "实际现金不能为空")
    @DecimalMin(value = "0", message = "实际现金不能小于0")
    @Schema(description = "关班时录入的实际现金")
    private BigDecimal actualCash;

    @Schema(description = "现金差异原因")
    private String cashDiffReason;
}
