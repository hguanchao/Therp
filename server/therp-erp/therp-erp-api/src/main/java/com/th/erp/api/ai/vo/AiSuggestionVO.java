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
@Schema(description = "AI建议")
public class AiSuggestionVO {

    @Schema(description = "主键id")
    private Long id;
    @Schema(description = "AI场景")
    private Integer scene;
    @Schema(description = "业务类型")
    private Integer bizType;
    @Schema(description = "业务单据id")
    private Long bizId;
    @Schema(description = "建议内容")
    private String suggestionJson;
    @Schema(description = "置信度")
    private BigDecimal confidence;
    @Schema(description = "建议状态")
    private Integer status;
    @Schema(description = "采纳人id")
    private Long acceptedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "采纳时间")
    private Date acceptedAt;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "过期时间")
    private Date expiresAt;
}
