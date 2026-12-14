package com.th.erp.api.reporting.vo;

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
public class StoreInventoryReportVO {

    private Long storeId;

    @ExcelProperty("门店")
    private String storeName;

    private Long warehouseId;

    @ExcelProperty("商品编码")
    private String productCode;

    @ExcelProperty("商品名称")
    private String productName;

    @ExcelProperty("单位")
    private String unit;

    private Long batchId;

    @ExcelProperty("批号")
    private String batchNo;

    @ExcelProperty("生产日期")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date productionDate;

    @ExcelProperty("到期日期")
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date expiryDate;

    @ExcelProperty("现存量")
    private BigDecimal qty;

    @ExcelProperty("可用量")
    private BigDecimal availableQty;

    @ExcelProperty("在途量")
    private BigDecimal inTransitQty;

    @ExcelProperty("单位成本")
    private BigDecimal unitCost;
}
