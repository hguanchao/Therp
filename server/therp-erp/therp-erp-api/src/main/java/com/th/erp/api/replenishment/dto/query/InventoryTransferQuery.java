package com.th.erp.api.replenishment.dto.query;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import com.th.common.jdbc.provider.Query;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 调拨单查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "库存调拨单")
public class InventoryTransferQuery extends Query {

    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "门店id")
    private Long storeId;
    @Schema(description = "来源补货申请id")
    private Long requestId;
    @Schema(description = "调拨单号")
    private String transferNo;
    @Schema(description = "调拨状态 1=已创建 2=已发货 3=部分收货 4=已收货 5=已关闭")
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
