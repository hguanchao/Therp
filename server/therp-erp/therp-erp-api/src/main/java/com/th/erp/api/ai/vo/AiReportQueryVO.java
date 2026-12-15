package com.th.erp.api.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * AI 报表问数结果
 */
@Data
@Schema(description = "AI 报表问数")
public class AiReportQueryVO {

    @Schema(description = "queryid")
    private Long queryId;
    @Schema(description = "场景")
    private Integer scene;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "置信度")
    private BigDecimal confidence;
    @Schema(description = "queryPlan")
    private Map<String, Object> queryPlan;
    private List<String> columns = new ArrayList<>();
    private List<Map<String, Object>> rows = new ArrayList<>();
    @Schema(description = "summary")
    private String summary;
    @Schema(description = "truncated")
    private Boolean truncated;
    @Schema(description = "scopeNote")
    private String scopeNote;
}
