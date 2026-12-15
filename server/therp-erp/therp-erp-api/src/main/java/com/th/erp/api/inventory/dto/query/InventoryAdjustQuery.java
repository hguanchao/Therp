package com.th.erp.api.inventory.dto.query;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 库存调整单查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "库存调整单")
public class InventoryAdjustQuery extends Query {

    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "库存调整单号")
    private String adjustNo;
    @Schema(description = "仓库id")
    private Long warehouseId;
    @Schema(description = "调整类型 1=盘盈 2=盘亏 3=报损")
    private Integer adjustType;
    @Schema(description = "单据状态 1=草稿 2=已过账 3=已取消")
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "开始日期")
    private Date startDate;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "结束日期")
    private Date endDate;
}
