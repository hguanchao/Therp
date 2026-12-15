package com.th.erp.api.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 会计期间操作参数
 */
@Data
@Schema(description = "会计期间")
public class FinPeriodDTO {

    @NotNull(message = "所属公司不能为空")
    @Schema(description = "所属公司id")
    private Long companyId;

    @NotBlank(message = "会计期间不能为空")
    @Schema(description = "会计期间")
    private String period;
}
