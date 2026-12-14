package com.th.erp.api.replenishment.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 门店收货展示对象
 */
@Data
public class StoreReceiptVO {

    private Long id;
    private Long companyId;
    private String receiptNo;
    private Long transferId;
    private Long storeId;
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date receiptDate;

    private String remark;
    private Long confirmedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date confirmedAt;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;

    private List<Line> lines;

    @Data
    public static class Line {
        private Long id;
        private Integer lineNo;
        private Long transferLineId;
        private Long productId;
        private Long batchId;
        private BigDecimal qty;
        private BigDecimal diffQty;
        private Integer diffReason;
    }
}
