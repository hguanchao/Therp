package com.th.erp.api.settlement.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 支付对账流水展示对象
 */
@Data
public class PaymentStatementVO implements Serializable {

    private Long id;

    private Long companyId;

    private Long storeId;

    @Schema(description = "业务日期")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date bizDate;

    private Integer paymentMethod;

    private String transactionNo;

    private BigDecimal amount;

    private String sourceFile;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date importedAt;
}
