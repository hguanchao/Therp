package com.th.erp.api.procurement.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 采购订单编辑参数
 */
@Data
@Schema(description = "采购订单")
public class PurchaseOrderDTO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "所属公司id")
    @NotNull(message = "所属公司不能为空")
    private Long companyId;

    @Schema(description = "供应商id")
    @NotNull(message = "供应商不能为空")
    private Long supplierId;

    @Schema(description = "仓库id")
    @NotNull(message = "收货仓库不能为空")
    private Long warehouseId;

    @Schema(description = "采购订单业务日期")
    @NotNull(message = "订单日期不能为空")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date orderDate;

    @Schema(description = "预计到货日期")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date expectedDate;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "订单明细")
    @Valid
    @NotEmpty(message = "采购订单明细不能为空")
    private List<Line> lines;

    @Data
    @Schema(description = "采购订单商品明细")
    public static class Line {

        @Schema(description = "商品id")
        @NotNull(message = "商品不能为空")
        private Long productId;

        @Schema(description = "数量")
        @NotNull(message = "采购数量不能为空")
        @DecimalMin(value = "0", inclusive = false, message = "采购数量必须大于0")
        private BigDecimal qty;

        @Schema(description = "含税采购单价")
        @NotNull(message = "采购单价不能为空")
        @DecimalMin(value = "0", message = "采购单价不能小于0")
        private BigDecimal price;

        @Schema(description = "税率百分比")
        @NotNull(message = "税率不能为空")
        @DecimalMin(value = "0", message = "税率不能小于0")
        @DecimalMax(value = "100", message = "税率不能大于100")
        private BigDecimal taxRate;
    }
}
