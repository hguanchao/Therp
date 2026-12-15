package com.th.erp.api.masterdata.dto.query;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 调价申请查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "价格Change")
public class PriceChangeQuery extends Query {

    @Schema(description = "公司id")
    private Long companyId;

    @Schema(description = "门店id")
    private Long storeId;

    @Schema(description = "商品id")
    private Long productId;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "申请开始时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date startTime;

    @Schema(description = "申请结束时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date endTime;
}
