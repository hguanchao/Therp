package com.th.erp.api.replenishment.dto;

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
 * 补货申请编辑参数
 */
@Data
@Schema(description = "补货申请")
public class ReplenishmentRequestDTO {

    @Schema(description = "id")
    private Long id;

    @NotNull(message = "所属公司不能为空")
    @Schema(description = "公司id")
    private Long companyId;

    @NotNull(message = "门店不能为空")
    @Schema(description = "门店id")
    private Long storeId;

    @NotNull(message = "申请日期不能为空")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "申请日期")
    private Date requestDate;

    @Schema(description = "备注")
    private String remark;

    @Valid
    @NotEmpty(message = "补货明细不能为空")
    @Schema(description = "明细列表")
    private List<Line> lines;

    @Data
    @Schema(description = "明细")
    public static class Line {

        @NotNull(message = "商品不能为空")
        @Schema(description = "商品id")
        private Long productId;

        @Schema(description = "目标库存（申请数量），建议量=目标库存-当前库存-在途库存")
        @NotNull(message = "目标库存不能为空")
        @DecimalMin(value = "0", inclusive = false, message = "申请数量必须大于0")
        private BigDecimal requestQty;
    }
}
