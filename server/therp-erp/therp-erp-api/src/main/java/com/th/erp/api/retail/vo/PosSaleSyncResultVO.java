package com.th.erp.api.retail.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * POS 离线销售批量同步结果
 */
@Data
public class PosSaleSyncResultVO {

    private int successCount;
    private int failedCount;
    private List<Item> items = new ArrayList<>();

    @Data
    public static class Item {
        private String clientSaleId;
        private Long saleId;
        private String saleNo;
        private Boolean success;
        private String message;
    }
}
