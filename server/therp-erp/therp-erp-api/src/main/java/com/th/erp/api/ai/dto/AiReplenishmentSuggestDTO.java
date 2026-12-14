package com.th.erp.api.ai.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * AI 补货建议参数
 */
@Data
public class AiReplenishmentSuggestDTO {

    @NotNull(message = "门店不能为空")
    private Long storeId;

    private List<Long> productIds;

    private Integer safetyDays;
}
