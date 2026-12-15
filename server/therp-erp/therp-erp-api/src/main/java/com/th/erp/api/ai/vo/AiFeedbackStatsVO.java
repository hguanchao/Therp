package com.th.erp.api.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.Map;

/**
 * AI 反馈统计
 */
@Schema(description = "AiFeedbackStats")
public record AiFeedbackStatsVO(
        @Schema(description = "待确认建议数") Long pending,
        @Schema(description = "已采纳建议数") Long accepted,
        @Schema(description = "已拒绝建议数") Long rejected,
        @Schema(description = "采纳率") BigDecimal acceptedRate,
        @Schema(description = "调用失败率") BigDecimal failureRate,
        @Schema(description = "低置信度建议比例") BigDecimal lowConfidenceRate,
        @Schema(description = "平均耗时毫秒") BigDecimal averageLatencyMs,
        @Schema(description = "拒绝原因分布") Map<String, Long> rejectReasons
) {
}
