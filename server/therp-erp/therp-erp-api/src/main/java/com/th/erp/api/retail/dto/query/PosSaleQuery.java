package com.th.erp.api.retail.dto.query;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import com.th.common.jdbc.provider.Query;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * POS 销售查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PosSaleQuery extends Query {

    private Long companyId;
    private Long storeId;
    private Long shiftId;
    private Long userId;
    private String saleNo;
    private String clientSaleId;
    private Integer status;
    private Integer saleType;
    private Integer syncStatus;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date startDate;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date endDate;
}
