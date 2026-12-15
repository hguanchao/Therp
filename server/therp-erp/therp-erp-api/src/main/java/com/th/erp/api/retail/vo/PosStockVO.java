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
@Schema(description = "POS库存")
public class PosStockVO {

    @Schema(description = "商品id")
    private Long productId;
    @Schema(description = "商品编码")
    private String productCode;
    @Schema(description = "商品名称")
    private String productName;
    @Schema(description = "单位")
    private String unit;
    @Schema(description = "效期预警天数")
    private Integer expiryWarnDays;
    @Schema(description = "库存批次id")
    private Long batchId;
    @Schema(description = "批次号")
    private String batchNo;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "生产日期")
    private Date productionDate;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "有效期至")
    private Date expiryDate;

    @Schema(description = "当前库存数量")
    private BigDecimal qty;
    @Schema(description = "单位成本")
    private BigDecimal unitCost;
    @Schema(description = "是否过期")
    private Boolean expired;
}
