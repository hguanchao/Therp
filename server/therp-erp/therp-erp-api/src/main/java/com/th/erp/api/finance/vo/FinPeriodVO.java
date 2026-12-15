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
@Schema(description = "会计期间")
public class FinPeriodVO {

    @Schema(description = "主键id")
    private Long id;
    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "会计期间")
    private String period;
    @Schema(description = "期间状态 1=开启 2=关闭")
    private Integer status;
    @Schema(description = "关闭人ID")
    private Long closedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "关闭时间")
    private Date closedAt;
}
