package com.th.erp.api.procurement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 采购收货红冲参数
 */
@Data
public class PurchaseReceiptReverseDTO {

    @NotBlank(message = "红冲原因不能为空")
    private String reason;
}
