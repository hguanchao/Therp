package com.th.erp.api.procurement.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 采购收货单展示对象
 */
@Data
public class PurchaseReceiptVO {

    private Long id;
    private Long companyId;
    private String receiptNo;
    private Long orderId;
    private Long supplierId;
    private Long warehouseId;
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date receiptDate;

    private String remark;
    private Long postedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date postedAt;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;

    private List<Line> lines;

    @Data
    public static class Line {
        private Long id;
        private Integer lineNo;
        private Long orderLineId;
        private Long productId;
        private BigDecimal qty;
        private String batchNo;

        @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
        private Date productionDate;

        @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
        private Date expiryDate;

        private Integer acceptanceResult;
        private BigDecimal price;
        private BigDecimal taxRate;
        private BigDecimal amount;
        private BigDecimal taxAmount;
        private BigDecimal netAmount;
    }
}
