package com.th.erp.api.inventory.dto;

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
 * 库存调整单保存参数
 */
@Data
@Schema(description = "库存调整单")
public class InventoryAdjustDTO {

    @Schema(description = "主键id")
    private Long id;

    @NotNull(message = "所属公司不能为空")
    @Schema(description = "所属公司id")
    private Long companyId;

    @NotNull(message = "仓库不能为空")
    @Schema(description = "仓库id")
    private Long warehouseId;

    @NotNull(message = "调整类型不能为空")
    @Schema(description = "调整类型 1=盘盈 2=盘亏 3=报损")
    private Integer adjustType;

    @NotNull(message = "调整日期不能为空")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "调整日期")
    private Date adjustDate;

    @Schema(description = "调整原因")
    private String reason;

    @Valid
    @NotEmpty(message = "调整明细不能为空")
    @Schema(description = "明细列表")
    private List<Line> lines;

    @Data
    @Schema(description = "库存调整单明细")
    public static class Line {

        @NotNull(message = "商品不能为空")
        @Schema(description = "商品id")
        private Long productId;

        @Schema(description = "库存批次id")
        private Long batchId;

        @NotNull(message = "调整数量不能为空")
        @DecimalMin(value = "0", inclusive = false, message = "调整数量必须大于0")
        @Schema(description = "调整数量")
        private BigDecimal qty;

        @DecimalMin(value = "0", message = "单位成本不能小于0")
        @Schema(description = "单位成本")
        private BigDecimal unitCost;

        @Schema(description = "行调整原因")
        private String reason;
    }
}
