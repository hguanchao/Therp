package com.th.erp.api.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * AI 补货建议参数
 */
@Data
@Schema(description = "AiReplenishmentSuggest")
public class AiReplenishmentSuggestDTO {

    @NotNull(message = "门店不能为空")
    @Schema(description = "门店id")
    private Long storeId;

    @Schema(description = "productid集合")
    private List<Long> productIds;

    @Schema(description = "safetyDays")
    private Integer safetyDays;
}
