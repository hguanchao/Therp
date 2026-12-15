package com.th.erp.api.retail.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * POS 门店库存展示对象
 */
@Data
@Schema(description = "Pos库存")
public class PosStockVO {

    @Schema(description = "商品id")
    private Long productId;
    @Schema(description = "商品编码")
    private String productCode;
    @Schema(description = "商品名称")
    private String productName;
    @Schema(description = "unit")
    private String unit;
    @Schema(description = "expiryWarnDays")
    private Integer expiryWarnDays;
    @Schema(description = "批次id")
    private Long batchId;
    @Schema(description = "batch编号")
    private String batchNo;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "生产日期")
    private Date productionDate;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "效期")
    private Date expiryDate;

    @Schema(description = "数量")
    private BigDecimal qty;
    @Schema(description = "unit成本")
    private BigDecimal unitCost;
    @Schema(description = "expired")
    private Boolean expired;
}
