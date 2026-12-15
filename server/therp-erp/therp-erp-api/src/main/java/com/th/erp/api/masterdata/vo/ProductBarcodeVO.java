package com.th.erp.api.masterdata.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品条码展示对象
 */
@Data
@Schema(description = "商品条码")
public class ProductBarcodeVO {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "商品id")
    private Long productId;

    @Schema(description = "条码")
    private String barcode;

    @Schema(description = "unit")
    private String unit;

    @Schema(description = "conversion比率")
    private BigDecimal conversionRate;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}
