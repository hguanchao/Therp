package com.th.erp.api.procurement.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 采购订单展示对象
 */
@Data
public class PurchaseOrderVO {

    private Long id;
    private Long companyId;
    private String orderNo;
    private Long supplierId;
    private Long warehouseId;
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date orderDate;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date expectedDate;

    private String remark;
    private Long submittedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date submittedAt;

    private Long approvedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date approvedAt;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;

    private List<Line> lines;

    @Data
    public static class Line {
        private Long id;
        private Integer lineNo;
        private Long productId;
        private BigDecimal qty;
        private BigDecimal receivedQty;
        private BigDecimal price;
        private BigDecimal taxRate;
        private BigDecimal amount;
        private BigDecimal taxAmount;
        private BigDecimal netAmount;
    }
}
