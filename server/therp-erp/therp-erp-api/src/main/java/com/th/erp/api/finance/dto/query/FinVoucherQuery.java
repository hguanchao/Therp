package com.th.erp.api.finance.dto.query;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import com.th.common.jdbc.provider.Query;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 会计凭证查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FinVoucherQuery extends Query {

    private Long companyId;
    private String voucherNo;
    private String period;
    private Integer sourceType;
    private Long sourceId;
    private Integer status;
    private Long accountId;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date startDate;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date endDate;
}
