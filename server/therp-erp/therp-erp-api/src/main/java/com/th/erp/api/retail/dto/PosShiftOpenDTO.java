package com.th.erp.api.retail.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * POS 开班参数
 */
@Data
public class PosShiftOpenDTO {

    @Schema(description = "所属公司id，可按门店自动推导")
    private Long companyId;

    @NotNull(message = "门店不能为空")
    private Long storeId;

    @NotNull(message = "备用金不能为空")
    @DecimalMin(value = "0", message = "备用金不能小于0")
    private BigDecimal openingCash;
}
