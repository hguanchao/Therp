package com.th.erp.api.replenishment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 在途库存展示对象
 */
@Data
@Schema(description = "InTransit")
public class InTransitVO implements Serializable {

    @Schema(description = "门店id")
    private Long storeId;

    @Schema(description = "商品id")
    private Long productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "transferid")
    private Long transferId;

    @Schema(description = "transfer编号")
    private String transferNo;

    @Schema(description = "请求id")
    private Long requestId;

    @Schema(description = "shipped数量")
    private BigDecimal shippedQty;

    @Schema(description = "received数量")
    private BigDecimal receivedQty;

    @Schema(description = "inTransit数量")
    private BigDecimal inTransitQty;
}
