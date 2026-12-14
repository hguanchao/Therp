package com.th.erp.api.ai.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * AI 补货建议结果
 */
@Data
public class AiReplenishmentSuggestVO {

    private Boolean fallback;
    private Long suggestionId;
    private List<Item> items = new ArrayList<>();

    @Data
    public static class Item {
        private Long productId;
        private String productCode;
        private String productName;
        private BigDecimal currentQty;
        private BigDecimal inTransitQty;
        private BigDecimal avgDailySales;
        private BigDecimal suggestedQty;
        private String reason;
    }
}
