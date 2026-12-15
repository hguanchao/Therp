package com.th.erp.api.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.util.Date;

/**
 * 会计期间展示对象
 */
@Data
@Schema(description = "FinPeriod")
public class FinPeriodVO {

    @Schema(description = "id")
    private Long id;
    @Schema(description = "公司id")
    private Long companyId;
    @Schema(description = "period")
    private String period;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "closedBy")
    private Long closedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "closedAt")
    private Date closedAt;
}
