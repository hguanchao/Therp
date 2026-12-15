package com.th.erp.api.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * AI 收货单识别参数
 */
@Data
@Schema(description = "AiReceiptExtract")
public class AiReceiptExtractDTO {

    @NotNull(message = "采购订单不能为空")
    @Schema(description = "采购单id")
    private Long purchaseOrderId;

    @Schema(description = "document名称")
    private String documentName;
}
