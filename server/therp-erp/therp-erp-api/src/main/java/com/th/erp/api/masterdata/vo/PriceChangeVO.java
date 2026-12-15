package com.th.erp.api.masterdata.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 调价申请展示对象
 */
@Data
@Schema(description = "价格Change")
public class PriceChangeVO implements Serializable {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "公司id")
    private Long companyId;

    @Schema(description = "门店id")
    private Long storeId;

    @Schema(description = "store商品id")
    private Long storeProductId;

    @Schema(description = "商品id")
    private Long productId;

    @Schema(description = "old价格")
    private BigDecimal oldPrice;

    @Schema(description = "new价格")
    private BigDecimal newPrice;

    @Schema(description = "生效时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date effectiveTime;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "reason")
    private String reason;

    @Schema(description = "appliedBy")
    private Long appliedBy;

    @Schema(description = "approvedBy")
    private Long approvedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "approvedAt")
    private Date approvedAt;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "创建时间")
    private Date createTime;
}
