package com.th.erp.api.retail.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * POS 离线销售批量同步结果
 */
@Data
@Schema(description = "POS 销售同步结果")
public class PosSaleSyncResultVO {

    @Schema(description = "成功数")
    private int successCount;
    @Schema(description = "失败数")
    private int failedCount;
    @Schema(description = "同步明细")
    private List<Item> items = new ArrayList<>();

    @Data
    @Schema(description = "条目")
    public static class Item {
        @Schema(description = "客户端销售id")
        private String clientSaleId;
        @Schema(description = "销售单id")
        private Long saleId;
        @Schema(description = "销售单号")
        private String saleNo;
        @Schema(description = "是否成功")
        private Boolean success;
        @Schema(description = "提示信息")
        private String message;
    }
}
