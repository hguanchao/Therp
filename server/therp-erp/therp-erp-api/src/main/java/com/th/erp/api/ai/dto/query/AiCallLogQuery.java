package com.th.erp.api.ai.dto.query;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import com.th.common.jdbc.provider.Query;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * AI 调用日志查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "AiCallLog")
public class AiCallLogQuery extends Query {

    @Schema(description = "用户id")
    private Long userId;
    @Schema(description = "场景")
    private Integer scene;
    @Schema(description = "biz类型")
    private Integer bizType;
    @Schema(description = "业务id")
    private Long bizId;
    @Schema(description = "状态")
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "开始日期")
    private Date startDate;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "结束日期")
    private Date endDate;
}
