package com.th.erp.api.procurement.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 采购收货红冲参数
 */
@Data
@Schema(description = "采购收货红冲参数")
public class PurchaseReceiptReverseDTO {

    @NotBlank(message = "红冲原因不能为空")
    @Schema(description = "红冲原因")
    private String reason;
}
