package com.th.erp.api.retail.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * POS 门店库存展示对象
 */
@Data
public class PosStockVO {

    private Long productId;
    private String productCode;
    private String productName;
    private String unit;
    private Integer expiryWarnDays;
    private Long batchId;
    private String batchNo;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date productionDate;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date expiryDate;

    private BigDecimal qty;
    private BigDecimal unitCost;
    private Boolean expired;
}
