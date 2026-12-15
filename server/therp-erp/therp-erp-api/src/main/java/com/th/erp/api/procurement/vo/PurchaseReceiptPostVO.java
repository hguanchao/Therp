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

    @Schema(description = "receiptid")
    private Long receiptId;
    @Schema(description = "receipt编号")
    private String receiptNo;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "inventoryTxnid集合")
    private List<Long> inventoryTxnIds;
    @Schema(description = "voucher编号")
    private String voucherNo;
}
