package com.th.erp.api.ai.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 日结异常检测结果
 */
@Data
public class AiSettlementAnomalyVO {

    private Long dailyId;
    private Boolean fallback;
    private Long suggestionId;
    private List<Risk> risks = new ArrayList<>();

    @Data
    public static class Risk {
        private String type;
        private String level;
        private String message;
        private String suggestion;
    }
}
