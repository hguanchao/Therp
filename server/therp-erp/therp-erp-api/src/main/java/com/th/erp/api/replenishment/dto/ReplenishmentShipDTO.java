package com.th.erp.api.replenishment.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

import java.util.List;

/**
 * 补货调拨出库参数
 */
@Data
@Schema(description = "ReplenishmentShip")
public class ReplenishmentShipDTO {

    @Schema(description = "fromWarehouseid")
    private Long fromWarehouseId;

    @Schema(description = "明细列表")
    private List<Line> lines;

    @Data
    @Schema(description = "明细")
    public static class Line {
        @Schema(description = "申请明细id")
        private Long requestLineId;
        @Schema(description = "批次id")
        private Long batchId;
    }
}
