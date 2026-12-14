package com.th.erp.api.finance.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.util.Date;

/**
 * 会计期间展示对象
 */
@Data
public class FinPeriodVO {

    private Long id;
    private Long companyId;
    private String period;
    private Integer status;
    private Long closedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date closedAt;
}
