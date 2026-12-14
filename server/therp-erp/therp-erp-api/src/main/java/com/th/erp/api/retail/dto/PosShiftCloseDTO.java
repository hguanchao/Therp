package com.th.erp.api.retail.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * POS 关班参数
 */
@Data
public class PosShiftCloseDTO {

    @NotNull(message = "实际现金不能为空")
    @DecimalMin(value = "0", message = "实际现金不能小于0")
    private BigDecimal actualCash;
}
