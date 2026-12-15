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
@Schema(description = "POS 销售单和退货单")
public class PosSaleDTO {

    @Schema(description = "客户端生成的销售唯一标识")
    @NotBlank(message = "客户端销售标识不能为空")
    private String clientSaleId;

    @NotNull(message = "门店不能为空")
    @Schema(description = "门店id")
    private Long storeId;

    @NotNull(message = "班次不能为空")
    @Schema(description = "POS班次id")
    private Long shiftId;

    @Schema(description = "业务日期")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date bizDate;

    @Schema(description = "是否离线销售")
    private Boolean offline;

    @Valid
    @NotEmpty(message = "销售明细不能为空")
    @Schema(description = "销售明细")
    private List<Item> items;

    @Valid
    @NotEmpty(message = "支付明细不能为空")
    @Schema(description = "支付列表")
    private List<Payment> payments;

    @Data
    @Schema(description = "POS 销售商品明细")
    public static class Item {

        @NotNull(message = "商品不能为空")
        @Schema(description = "商品id")
        private Long productId;

        @Schema(description = "库存批次id")
        private Long batchId;

        @NotNull(message = "数量不能为空")
        @DecimalMin(value = "0", inclusive = false, message = "数量必须大于0")
        @Schema(description = "数量")
        private BigDecimal qty;

        @Schema(description = "门店零售价")
        private BigDecimal retailPrice;
    }

    @Data
    @Schema(description = "POS 支付和退款明细")
    public static class Payment {

        @NotNull(message = "支付方式不能为空")
        @Schema(description = "支付方式")
        private Integer method;

        @NotNull(message = "支付金额不能为空")
        @DecimalMin(value = "0", message = "支付金额不能小于0")
        @Schema(description = "支付金额")
        private BigDecimal amount;

        @Schema(description = "支付或退款交易流水号")
        private String transactionNo;
    }
}
