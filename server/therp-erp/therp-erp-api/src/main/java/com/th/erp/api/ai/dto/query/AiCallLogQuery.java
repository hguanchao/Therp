package com.th.erp.api.ai.dto.query;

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
public class AiCallLogQuery extends Query {

    private Long userId;
    private Integer scene;
    private Integer bizType;
    private Long bizId;
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date startDate;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date endDate;
}
