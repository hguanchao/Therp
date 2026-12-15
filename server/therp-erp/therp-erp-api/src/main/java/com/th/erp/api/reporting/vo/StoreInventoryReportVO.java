package com.th.erp.api.reporting.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 门店库存报表
 */
@Data
@Schema(description = "门店库存报表")
public class StoreInventoryReportVO {

    @Schema(description = "门店id")
    private Long storeId;

    @ExcelProperty("门店")
    @Schema(description = "门店名称")
    private String storeName;

    @Schema(description = "仓库id")
    private Long warehouseId;

    @Schema(description = "商品id")
    private Long productId;

    @ExcelProperty("商品编码")
    @Schema(description = "商品编码")
    private String productCode;

    @ExcelProperty("商品名称")
    @Schema(description = "商品名称")
    private String productName;

    @ExcelProperty("品类")
    @Schema(description = "商品品类")
    private String category;

    @ExcelProperty("单位")
    @Schema(description = "单位")
    private String unit;

    @Schema(description = "库存批次id")
    private Long batchId;

    @ExcelProperty("批号")
    @Schema(description = "批次号")
    private String batchNo;

    @ExcelProperty("生产日期")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "生产日期")
    private Date productionDate;

    @ExcelProperty("到期日期")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "有效期至")
    private Date expiryDate;

    @ExcelProperty("现存量")
    @Schema(description = "当前库存数量")
    private BigDecimal qty;

    @ExcelProperty("可用量")
    @Schema(description = "可用库存数量")
    private BigDecimal availableQty;

    @ExcelProperty("在途量")
    @Schema(description = "在途数量")
    private BigDecimal inTransitQty;

    @ExcelProperty("单位成本")
    @Schema(description = "单位成本")
    private BigDecimal unitCost;
}
