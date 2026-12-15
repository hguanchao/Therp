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
@Schema(description = "门店商品")
public class StoreProductVO {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "公司id")
    private Long companyId;

    @Schema(description = "门店id")
    private Long storeId;

    @Schema(description = "商品id")
    private Long productId;

    @Schema(description = "零售价")
    private BigDecimal retailPrice;

    @Schema(description = "生效开始时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date effectiveStart;

    @Schema(description = "生效结束时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date effectiveEnd;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}
