package com.th.erp.api.replenishment.dto;

import lombok.Data;

import java.util.List;

/**
 * 补货调拨出库参数
 */
@Data
public class ReplenishmentShipDTO {

    private Long fromWarehouseId;

    private List<Line> lines;

    @Data
    public static class Line {
        private Long requestLineId;
        private Long batchId;
    }
}
