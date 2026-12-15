package com.th.erp.api.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * AI 反馈统计
 */
@Schema(description = "AiFeedbackStats")
public record AiFeedbackStatsVO(
        @Schema(description = "待确认建议数") Long pending,
        @Schema(description = "已采纳建议数") Long accepted,
        @Schema(description = "已拒绝建议数") Long rejected
) {
}
