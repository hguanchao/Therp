package com.th.erp.api.replenishment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 在途库存展示对象
 */
@Data
public class InTransitVO implements Serializable {

    private Long storeId;

    private Long productId;

    private String productCode;

    private String productName;

    private Long transferId;

    private String transferNo;

    private Long requestId;

    @Schema(description = "已发数量")
    private BigDecimal shippedQty;

    @Schema(description = "已收数量")
    private BigDecimal receivedQty;

    @Schema(description = "在途数量")
    private BigDecimal inTransitQty;
}
