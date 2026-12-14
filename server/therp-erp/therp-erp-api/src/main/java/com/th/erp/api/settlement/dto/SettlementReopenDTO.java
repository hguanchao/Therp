package com.th.erp.api.settlement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 日结反结账参数
 */
@Data
public class SettlementReopenDTO {

    @NotBlank(message = "反结账原因不能为空")
    private String reason;
}
