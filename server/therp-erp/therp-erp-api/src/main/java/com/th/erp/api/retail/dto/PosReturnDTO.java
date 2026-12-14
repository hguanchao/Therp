package com.th.erp.api.retail.dto;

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
public class PosReturnDTO {

    @NotBlank(message = "客户端退货标识不能为空")
    private String clientSaleId;

    @NotNull(message = "门店不能为空")
    private Long storeId;

    @NotNull(message = "班次不能为空")
    private Long shiftId;

    @NotNull(message = "原销售单不能为空")
    private Long originalSaleId;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date bizDate;

    @Valid
    @NotEmpty(message = "退货明细不能为空")
    private List<Item> items;

    @Valid
    @NotEmpty(message = "退款明细不能为空")
    private List<Payment> payments;

    @Data
    public static class Item {

        @NotNull(message = "商品不能为空")
        private Long productId;

        @NotNull(message = "退货数量不能为空")
        @DecimalMin(value = "0", inclusive = false, message = "退货数量必须大于0")
        private BigDecimal qty;
    }

    @Data
    public static class Payment {

        @NotNull(message = "退款方式不能为空")
        private Integer method;

        @NotNull(message = "退款金额不能为空")
        @DecimalMin(value = "0", inclusive = false, message = "退款金额必须大于0")
        private BigDecimal amount;

        private String transactionNo;
    }
}
