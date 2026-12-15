package com.th.erp.api.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * AI 补货建议结果
 */
@Data
@Schema(description = "AiReplenishmentSuggest")
public class AiReplenishmentSuggestVO {

    @Schema(description = "fallback")
    private Boolean fallback;
    @Schema(description = "suggestionid")
    private Long suggestionId;
    private List<Item> items = new ArrayList<>();

    @Data
    @Schema(description = "条目")
    public static class Item {
        @Schema(description = "商品id")
        private Long productId;
        @Schema(description = "商品编码")
        private String productCode;
        @Schema(description = "商品名称")
        private String productName;
        @Schema(description = "current数量")
        private BigDecimal currentQty;
        @Schema(description = "inTransit数量")
        private BigDecimal inTransitQty;
        @Schema(description = "日均销量")
        private BigDecimal avgDailySales;
        @Schema(description = "suggested数量")
        private BigDecimal suggestedQty;
        @Schema(description = "公式基线数量")
        private BigDecimal formulaQty;
        @Schema(description = "临期库存数量")
        private BigDecimal expiryRiskQty;
        @Schema(description = "近期趋势系数")
        private BigDecimal trendFactor;
        @Schema(description = "reason")
        private String reason;
    }
}
