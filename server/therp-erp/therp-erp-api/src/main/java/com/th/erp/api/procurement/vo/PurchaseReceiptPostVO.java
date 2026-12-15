package com.th.erp.api.procurement.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

import java.util.List;

/**
 * 采购入库过账结果
 */
@Data
@Schema(description = "采购收货过账结果")
public class PurchaseReceiptPostVO {

    @Schema(description = "收货单id")
    private Long receiptId;
    @Schema(description = "收货单号")
    private String receiptNo;
    @Schema(description = "收货状态")
    private Integer status;
    @Schema(description = "库存流水id集合")
    private List<Long> inventoryTxnIds;
    @Schema(description = "会计凭证号")
    private String voucherNo;
}
