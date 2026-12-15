package com.th.erp.api.inventory.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 仓库库存批次查询结果
 */
@Data
@Schema(description = "仓库库存批次")
public class InventoryStockVO {

    @Schema(description = "仓库id")
    private Long warehouseId;
    @Schema(description = "商品id")
    private Long productId;
    @Schema(description = "商品编码")
    private String productCode;
    @Schema(description = "商品名称")
    private String productName;
    @Schema(description = "库存批次id")
    private Long batchId;
    @Schema(description = "批号")
    private String batchNo;
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "生产日期")
    private Date productionDate;
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "有效期至")
    private Date expiryDate;
    @Schema(description = "数量")
    private BigDecimal qty;
    @Schema(description = "单位成本")
    private BigDecimal unitCost;
    @Schema(description = "是否启用批次管理 0=否 1=是")
    private Integer batchManaged;
}
