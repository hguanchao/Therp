package com.th.erp.api.replenishment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 在途库存展示对象
 */
@Data
@Schema(description = "在途库存")
public class InTransitVO implements Serializable {

    @Schema(description = "门店id")
    private Long storeId;

    @Schema(description = "商品id")
    private Long productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "调拨单id")
    private Long transferId;

    @Schema(description = "调拨单号")
    private String transferNo;

    @Schema(description = "补货申请id")
    private Long requestId;

    @Schema(description = "发货数量")
    private BigDecimal shippedQty;

    @Schema(description = "收货数量")
    private BigDecimal receivedQty;

    @Schema(description = "收货差异核销数量")
    private BigDecimal diffQty;

    @Schema(description = "在途数量")
    private BigDecimal inTransitQty;
}
