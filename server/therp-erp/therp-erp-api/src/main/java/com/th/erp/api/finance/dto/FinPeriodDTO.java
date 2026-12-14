package com.th.erp.api.finance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 会计期间操作参数
 */
@Data
public class FinPeriodDTO {

    @NotNull(message = "所属公司不能为空")
    private Long companyId;

    @NotBlank(message = "会计期间不能为空")
    private String period;
}
