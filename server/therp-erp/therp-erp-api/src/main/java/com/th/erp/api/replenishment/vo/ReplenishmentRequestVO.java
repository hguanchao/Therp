package com.th.erp.api.replenishment.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 补货申请展示对象
 */
@Data
public class ReplenishmentRequestVO {

    private Long id;
    private Long companyId;
    private Long storeId;
    private String requestNo;
    private Integer status;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date requestDate;

    private String remark;
    private Long submittedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date submittedAt;

    private Long approvedBy;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date approvedAt;

    private String approveRemark;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;

    private List<Line> lines;

    @Data
    public static class Line {
        private Long id;
        private Integer lineNo;
        private Long productId;
        private BigDecimal currentQty;
        private BigDecimal inTransitQty;
        private BigDecimal suggestedQty;
        private BigDecimal requestQty;
        private BigDecimal approvedQty;
    }
}
