package com.th.erp.api.procurement.vo;

import lombok.Data;

import java.util.List;

/**
 * 采购入库过账结果
 */
@Data
public class PurchaseReceiptPostVO {

    private Long receiptId;
    private String receiptNo;
    private Integer status;
    private List<Long> inventoryTxnIds;
    private String voucherNo;
}
