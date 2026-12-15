package com.th.erp.api.ai.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * AI 报表问数结果
 */
@Data
public class AiReportQueryVO {

    private Long queryId;
    private Integer scene;
    private Integer status;
    private BigDecimal confidence;
    private Map<String, Object> queryPlan;
    private List<String> columns = new ArrayList<>();
    private List<Map<String, Object>> rows = new ArrayList<>();
    private String summary;
    private Boolean truncated;
    private String scopeNote;
}
