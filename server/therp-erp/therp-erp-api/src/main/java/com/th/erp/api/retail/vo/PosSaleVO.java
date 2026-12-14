package com.th.erp.api.retail.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * POS 销售单展示对象
 */
@Data
public class PosSaleVO {

    private Long id;
    private Long companyId;
    private Long storeId;
    private Long shiftId;
    private String saleNo;
    private String clientSaleId;
    private Integer saleType;
    private Long originalSaleId;
    private String originalSaleNo;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date bizDate;

    private Integer status;
    private BigDecimal grossAmount;
    private BigDecimal discountAmount;
    private BigDecimal netAmount;
    private BigDecimal taxAmount;
    private BigDecimal costAmount;
    private Integer offlineFlag;
    private Integer syncStatus;
    private Long dailyId;
    private Long cashierId;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;

    private List<Line> lines;
    private List<Payment> payments;

    @Data
    public static class Line {
        private Long id;
        private Integer lineNo;
        private Long productId;
        private String productCode;
        private String productName;
        private Long batchId;
        private BigDecimal qty;
        private BigDecimal retailPrice;
        private BigDecimal netAmount;
        private BigDecimal taxRate;
        private BigDecimal taxAmount;
        private BigDecimal costUnit;
        private BigDecimal costAmount;
    }

    @Data
    public static class Payment {
        private Long id;
        private Integer paymentMethod;
        private BigDecimal amount;
        private String transactionNo;
        private Integer status;
    }
}
