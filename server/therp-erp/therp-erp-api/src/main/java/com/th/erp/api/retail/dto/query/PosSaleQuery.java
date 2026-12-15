package com.th.erp.api.retail.dto.query;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import com.th.common.jdbc.provider.Query;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * POS 销售查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "POS 销售单展示对象")
public class PosSaleQuery extends Query {

    @Schema(description = "公司id")
    private Long companyId;
    @Schema(description = "门店id")
    private Long storeId;
    @Schema(description = "班次id")
    private Long shiftId;
    @Schema(description = "用户id")
    private Long userId;
    @Schema(description = "销售单号")
    private String saleNo;
    @Schema(description = "客户端销售单id")
    private String clientSaleId;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "销售类型")
    private Integer saleType;
    @Schema(description = "同步状态")
    private Integer syncStatus;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "开始日期")
    private Date startDate;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "结束日期")
    private Date endDate;
}
