package com.th.erp.api.masterdata.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 门店商品展示对象
 */
@Data
@Schema(description = "门店可售商品、零售价及生效期间")
public class StoreProductVO {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "所属公司id")
    private Long companyId;

    @Schema(description = "门店id")
    private Long storeId;

    @Schema(description = "商品id")
    private Long productId;

    @Schema(description = "门店零售价")
    private BigDecimal retailPrice;

    @Schema(description = "价格生效开始时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date effectiveStart;

    @Schema(description = "价格生效结束时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date effectiveEnd;

    @Schema(description = "状态 0=停售 1=上架")
    private Integer status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}
