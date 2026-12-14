package com.th.erp.api.settlement.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 日结展示对象
 */
@Data
public class DailySettlementVO {

    private Long id;
    private Long companyId;
    private Long storeId;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date bizDate;

    private Integer status;
    private BigDecimal grossSales;
    private BigDecimal returnAmount;
    private BigDecimal netSales;
    private BigDecimal taxAmount;
    private BigDecimal costAmount;
    private BigDecimal expectedCash;
    private BigDecimal actualCash;
    private BigDecimal cashDiff;
    private BigDecimal totalDiff;
    private Long voucherId;
    private String voucherNo;
    private Long confirmedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date confirmedAt;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;

    private List<Payment> payments;
    private List<Diff> diffs;

    @Data
    public static class Payment {
        private Long id;
        private Integer paymentMethod;
        private BigDecimal expectedAmount;
        private BigDecimal actualAmount;
        private BigDecimal difference;
        private String remark;
    }

    @Data
    public static class Diff {
        private Long id;
        private Integer paymentMethod;
        private BigDecimal difference;
        private String reason;
        private Integer status;
        private Long appliedBy;
        private Long approvedBy;
        private Date approvedAt;
    }
}
