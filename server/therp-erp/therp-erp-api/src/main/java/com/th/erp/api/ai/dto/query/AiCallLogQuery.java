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
@Schema(description = "AI 模型和规则调用审计日志")
public class AiCallLogQuery extends Query {

    @Schema(description = "用户id")
    private Long userId;
    @Schema(description = "AI场景 1=收货识别 2=补货建议 3=日结异常 4=报表问数 5=凭证建议")
    private Integer scene;
    @Schema(description = "业务类型码")
    private Integer bizType;
    @Schema(description = "业务单据ID")
    private Long bizId;
    @Schema(description = "调用状态 1=成功 2=失败 3=超时 4=限流")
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
