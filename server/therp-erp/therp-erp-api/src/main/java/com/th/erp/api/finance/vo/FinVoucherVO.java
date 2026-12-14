package com.th.erp.api.finance.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 会计凭证展示对象
 */
@Data
public class FinVoucherVO {

    private Long id;
    private Long companyId;
    private String voucherNo;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    private Date voucherDate;

    private String period;
    private Integer sourceType;
    private Long sourceId;
    private Integer status;
    private BigDecimal totalDebit;
    private BigDecimal totalCredit;
    private Date postedAt;
    private Long postedBy;
    private Long reversedVoucherId;
    private Date createTime;
    private List<Line> lines;

    @Data
    public static class Line {
        private Long id;
        private Integer lineNo;
        private Long accountId;
        private String accountCode;
        private String accountName;
        private String summary;
        private BigDecimal debit;
        private BigDecimal credit;
        private Long storeId;
        private Long productId;
    }
}
