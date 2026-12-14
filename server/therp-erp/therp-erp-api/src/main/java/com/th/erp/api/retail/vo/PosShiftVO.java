package com.th.erp.api.retail.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * POS 班次展示对象
 */
@Data
public class PosShiftVO {

    private Long id;
    private Long companyId;
    private Long storeId;
    private String shiftNo;
    private Long userId;
    private Integer status;
    private BigDecimal openingCash;
    private BigDecimal expectedCash;
    private BigDecimal actualCash;
    private BigDecimal cashDiff;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date openedAt;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date closedAt;
}
