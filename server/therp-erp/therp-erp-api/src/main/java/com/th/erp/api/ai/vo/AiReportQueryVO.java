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

    @Schema(description = "查询id")
    private Long queryId;
    @Schema(description = "AI场景")
    private Integer scene;
    @Schema(description = "建议状态")
    private Integer status;
    @Schema(description = "置信度")
    private BigDecimal confidence;
    @Schema(description = "查询条件")
    private Map<String, Object> queryPlan;
    @Schema(description = "结果列")
    private List<String> columns = new ArrayList<>();
    @Schema(description = "查询结果")
    private List<Map<String, Object>> rows = new ArrayList<>();
    @Schema(description = "文字摘要")
    private String summary;
    @Schema(description = "是否截断")
    private Boolean truncated;
    @Schema(description = "数据范围说明")
    private String scopeNote;
}
