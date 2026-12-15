package com.th.erp.api.reporting.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Date;
import java.util.Set;

/**
 * 报表查询条件
 */
@Data
public class ReportQuery {

    private Integer reportType;

    @JsonIgnore
    private Set<Long> allowedCompanyIds;

    @JsonIgnore
    private Set<Long> allowedStoreIds;

    @Schema(description = "所属公司id")
    private Long companyId;

    private Long storeId;
    private Long productId;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date startDate;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date endDate;

    private Boolean expiryWarnOnly;
    private Boolean diffOnly;
}
