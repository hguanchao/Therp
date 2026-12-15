package com.th.erp.api.retail.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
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
 * POS 退货参数
 */
@Data
@Schema(description = "POS 销售单和退货单")
public class PosReturnDTO {

    @NotBlank(message = "客户端退货标识不能为空")
    @Schema(description = "客户端生成的销售唯一标识")
    private String clientSaleId;

    @NotNull(message = "门店不能为空")
    @Schema(description = "门店id")
    private Long storeId;

    @NotNull(message = "班次不能为空")
    @Schema(description = "POS班次id")
    private Long shiftId;

    @NotNull(message = "原销售单不能为空")
    @Schema(description = "退货对应的原销售单id")
    private Long originalSaleId;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "业务日期")
    private Date bizDate;

    @Valid
    @NotEmpty(message = "退货明细不能为空")
    @Schema(description = "退货明细")
    private List<Item> items;

    @Valid
    @NotEmpty(message = "退款明细不能为空")
    @Schema(description = "支付列表")
    private List<Payment> payments;

    @Data
    @Schema(description = "POS 销售商品明细")
    public static class Item {

        @NotNull(message = "商品不能为空")
        @Schema(description = "商品id")
        private Long productId;

        @NotNull(message = "退货数量不能为空")
        @DecimalMin(value = "0", inclusive = false, message = "退货数量必须大于0")
        @Schema(description = "数量")
        private BigDecimal qty;
    }

    @Data
    @Schema(description = "POS 支付和退款明细")
    public static class Payment {

        @NotNull(message = "退款方式不能为空")
        @Schema(description = "退款方式")
        private Integer method;

        @NotNull(message = "退款金额不能为空")
        @DecimalMin(value = "0", inclusive = false, message = "退款金额必须大于0")
        @Schema(description = "支付金额")
        private BigDecimal amount;

        @Schema(description = "支付或退款交易流水号")
        private String transactionNo;
    }
}
