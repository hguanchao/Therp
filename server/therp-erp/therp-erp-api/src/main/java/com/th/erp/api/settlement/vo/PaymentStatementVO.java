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
@Schema(description = "支付Statement")
public class PaymentStatementVO implements Serializable {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "公司id")
    private Long companyId;

    @Schema(description = "门店id")
    private Long storeId;

    @Schema(description = "业务日期")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date bizDate;

    @Schema(description = "支付方式")
    private Integer paymentMethod;

    @Schema(description = "交易流水号")
    private String transactionNo;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "sourceFile")
    private String sourceFile;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "importedAt")
    private Date importedAt;
}
