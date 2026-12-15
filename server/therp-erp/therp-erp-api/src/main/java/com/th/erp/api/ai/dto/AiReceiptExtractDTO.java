package com.th.erp.api.ai.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * AI 收货单识别参数
 */
@Data
public class AiReceiptExtractDTO {

    @NotNull(message = "采购订单不能为空")
    private Long purchaseOrderId;

    private String documentName;
}
