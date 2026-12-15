package com.th.erp.api.inventory.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 库存调整单展示对象
 */
@Data
@Schema(description = "库存调整单")
public class InventoryAdjustVO {

    @Schema(description = "主键id")
    private Long id;
    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "库存调整单号")
    private String adjustNo;
    @Schema(description = "仓库id")
    private Long warehouseId;
    @Schema(description = "仓库名称")
    private String warehouseName;
    @Schema(description = "调整类型 1=盘盈 2=盘亏 3=报损")
    private Integer adjustType;
    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "调整日期")
    private Date adjustDate;
    @Schema(description = "单据状态 1=草稿 2=已过账 3=已取消")
    private Integer status;
    @Schema(description = "调整原因")
    private String reason;
    @Schema(description = "过账人ID")
    private Long postedBy;
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "过账时间")
    private Date postedAt;
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "创建时间")
    private Date createTime;
    @Schema(description = "明细列表")
    private List<Line> lines;

    @Data
    @Schema(description = "库存调整单明细")
    public static class Line {
        @Schema(description = "主键id")
        private Long id;
        @Schema(description = "单据行号")
        private Integer lineNo;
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
        @Schema(description = "调整数量")
        private BigDecimal qty;
        @Schema(description = "单位成本")
        private BigDecimal unitCost;
        @Schema(description = "金额")
        private BigDecimal amount;
        @Schema(description = "行调整原因")
        private String reason;
    }
}
