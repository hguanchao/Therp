package com.th.erp.api.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 日结异常检测结果
 */
@Data
@Schema(description = "AiSettlementAnomaly")
public class AiSettlementAnomalyVO {

    @Schema(description = "日结id")
    private Long dailyId;
    @Schema(description = "fallback")
    private Boolean fallback;
    @Schema(description = "suggestionid")
    private Long suggestionId;
    private List<Risk> risks = new ArrayList<>();

    @Data
    @Schema(description = "风险")
    public static class Risk {
        @Schema(description = "类型")
        private String type;
        @Schema(description = "level")
        private String level;
        @Schema(description = "消息")
        private String message;
        @Schema(description = "suggestion")
        private String suggestion;
    }
}
