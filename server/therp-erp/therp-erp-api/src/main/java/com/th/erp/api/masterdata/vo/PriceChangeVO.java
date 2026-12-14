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
public class PriceChangeVO implements Serializable {

    private Long id;

    private Long companyId;

    private Long storeId;

    private Long storeProductId;

    private Long productId;

    private BigDecimal oldPrice;

    private BigDecimal newPrice;

    @Schema(description = "生效时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date effectiveTime;

    private Integer status;

    private String reason;

    private Long appliedBy;

    private Long approvedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date approvedAt;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}
