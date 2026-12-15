package com.th.erp.api.procurement.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 采购收货单编辑参数
 */
@Data
@Schema(description = "采购收货单")
public class PurchaseReceiptDTO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "所属公司id")
    @NotNull(message = "所属公司不能为空")
    private Long companyId;

    @Schema(description = "采购订单id")
    @NotNull(message = "采购订单不能为空")
    private Long orderId;

    @Schema(description = "收货日期")
    @NotNull(message = "收货日期不能为空")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date receiptDate;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "收货明细")
    @Valid
    @NotEmpty(message = "收货明细不能为空")
    private List<Line> lines;

    @Data
    @Schema(description = "采购收货明细、批次和验收结果")
    public static class Line {

        @Schema(description = "采购订单明细id")
        @NotNull(message = "采购订单明细不能为空")
        private Long orderLineId;

        @Schema(description = "商品id")
        @NotNull(message = "商品不能为空")
        private Long productId;

        @Schema(description = "数量")
        @NotNull(message = "实收数量不能为空")
        @DecimalMin(value = "0", inclusive = false, message = "实收数量必须大于0")
        private BigDecimal qty;

        @Schema(description = "批次号")
        private String batchNo;

        @Schema(description = "生产日期")
        @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
        @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
        private Date productionDate;

        @Schema(description = "到期日期")
        @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
        @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
        private Date expiryDate;

        @Schema(description = "验收结果 1=合格 2=不合格")
        private Integer acceptanceResult;
    }
}
