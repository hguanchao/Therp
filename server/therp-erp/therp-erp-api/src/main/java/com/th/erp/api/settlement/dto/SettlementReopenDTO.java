package com.th.erp.api.settlement.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 日结反结账参数
 */
@Data
@Schema(description = "日结反结账参数")
public class SettlementReopenDTO {

    @NotBlank(message = "反结账原因不能为空")
    @Schema(description = "反结账原因")
    private String reason;
}
