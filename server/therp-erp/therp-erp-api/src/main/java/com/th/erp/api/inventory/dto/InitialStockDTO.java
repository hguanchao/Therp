package com.th.erp.api.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 期初库存导入行
 */
@Data
public class InitialStockDTO {

    @NotNull private Long companyId;
    @NotNull private Long warehouseId;
    @NotNull private Long productId;
    private String batchNo;
    private Date productionDate;
    private Date expiryDate;

    @NotNull
    @DecimalMin(value = "0", message = "期初数量不能小于0")
    private BigDecimal qty;

    @NotNull
    @DecimalMin(value = "0", message = "单位成本不能小于0")
    private BigDecimal unitCost;
}
