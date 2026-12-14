package com.th.erp.api.ai.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * AI 建议展示对象
 */
@Data
public class AiSuggestionVO {

    private Long id;
    private Integer scene;
    private Integer bizType;
    private Long bizId;
    private String suggestionJson;
    private BigDecimal confidence;
    private Integer status;
    private Long acceptedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date acceptedAt;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date expiresAt;
}
