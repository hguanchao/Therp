package com.th.erp.api.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 凭证红冲参数
 */
@Data
@Schema(description = "凭证红冲参数")
public class FinVoucherReverseDTO {

    @NotBlank(message = "红冲原因不能为空")
    @Schema(description = "红冲原因")
    private String reason;
}
