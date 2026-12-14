package com.th.erp.api.retail.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * POS 销售提交参数
 */
@Data
public class PosSaleDTO {

    @Schema(description = "客户端销售唯一标识")
    @NotBlank(message = "客户端销售标识不能为空")
    private String clientSaleId;

    @NotNull(message = "门店不能为空")
    private Long storeId;

    @NotNull(message = "班次不能为空")
    private Long shiftId;

    @Schema(description = "业务日期，默认当天")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date bizDate;

    @Schema(description = "是否离线销售")
    private Boolean offline;

    @Valid
    @NotEmpty(message = "销售明细不能为空")
    private List<Item> items;

    @Valid
    @NotEmpty(message = "支付明细不能为空")
    private List<Payment> payments;

    @Data
    public static class Item {

        @NotNull(message = "商品不能为空")
        private Long productId;

        @Schema(description = "批次id，非批次商品不传")
        private Long batchId;

        @NotNull(message = "数量不能为空")
        @DecimalMin(value = "0", inclusive = false, message = "数量必须大于0")
        private BigDecimal qty;

        @Schema(description = "客户端展示价格，服务端以门店零售价为准")
        private BigDecimal retailPrice;
    }

    @Data
    public static class Payment {

        @NotNull(message = "支付方式不能为空")
        private Integer method;

        @NotNull(message = "支付金额不能为空")
        @DecimalMin(value = "0", message = "支付金额不能小于0")
        private BigDecimal amount;

        private String transactionNo;
    }
}
