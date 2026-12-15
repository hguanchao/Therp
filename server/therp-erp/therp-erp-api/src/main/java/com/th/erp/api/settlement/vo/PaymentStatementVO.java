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
@Schema(description = "微信和支付宝支付对账流水")
public class PaymentStatementVO implements Serializable {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "所属公司id")
    private Long companyId;

    @Schema(description = "门店id")
    private Long storeId;

    @Schema(description = "业务日期")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date bizDate;

    @Schema(description = "支付方式 2=微信 3=支付宝")
    private Integer paymentMethod;

    @Schema(description = "支付或退款交易流水号")
    private String transactionNo;

    @Schema(description = "金额")
    private BigDecimal amount;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "支付交易时间")
    private Date tradeTime;

    @Schema(description = "来源文件名")
    private String sourceFile;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "导入时间")
    private Date importedAt;
}
