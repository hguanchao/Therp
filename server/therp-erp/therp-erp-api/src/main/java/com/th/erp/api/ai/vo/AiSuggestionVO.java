package com.th.erp.api.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * AI 建议展示对象
 */
@Data
@Schema(description = "AiSuggestion")
public class AiSuggestionVO {

    @Schema(description = "id")
    private Long id;
    @Schema(description = "场景")
    private Integer scene;
    @Schema(description = "biz类型")
    private Integer bizType;
    @Schema(description = "业务id")
    private Long bizId;
    @Schema(description = "suggestionJson")
    private String suggestionJson;
    @Schema(description = "置信度")
    private BigDecimal confidence;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "acceptedBy")
    private Long acceptedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "acceptedAt")
    private Date acceptedAt;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "expiresAt")
    private Date expiresAt;
}
