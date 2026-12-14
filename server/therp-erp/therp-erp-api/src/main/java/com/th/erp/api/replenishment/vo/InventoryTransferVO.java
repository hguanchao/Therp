package com.th.erp.api.replenishment.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 调拨单展示对象
 */
@Data
public class InventoryTransferVO {

    private Long id;
    private Long companyId;
    private String transferNo;
    private Long requestId;
    private Long fromWarehouseId;
    private Long toStoreId;
    private Long toWarehouseId;
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date shipDate;

    private Long shippedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date shippedAt;

    private String remark;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;

    private List<Line> lines;

    @Data
    public static class Line {
        private Long id;
        private Integer lineNo;
        private Long productId;
        private Long batchId;
        private BigDecimal qty;
        private BigDecimal receivedQty;
        private BigDecimal unitCost;
        private BigDecimal amount;
    }
}
