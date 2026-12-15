package com.th.erp.api.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;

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
@Schema(description = "Fin凭证")
public class FinVoucherVO {

    @Schema(description = "id")
    private Long id;
    @Schema(description = "公司id")
    private Long companyId;
    @Schema(description = "voucher编号")
    private String voucherNo;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "voucher日期")
    private Date voucherDate;

    @Schema(description = "period")
    private String period;
    @Schema(description = "source类型")
    private Integer sourceType;
    @Schema(description = "sourceid")
    private Long sourceId;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "总数Debit")
    private BigDecimal totalDebit;
    @Schema(description = "总数Credit")
    private BigDecimal totalCredit;
    @Schema(description = "postedAt")
    private Date postedAt;
    @Schema(description = "postedBy")
    private Long postedBy;
    @Schema(description = "reversed凭证id")
    private Long reversedVoucherId;
    @Schema(description = "创建时间")
    private Date createTime;
    @Schema(description = "明细列表")
    private List<Line> lines;

    @Data
    @Schema(description = "明细")
    public static class Line {
        @Schema(description = "id")
        private Long id;
        @Schema(description = "行号")
        private Integer lineNo;
        @Schema(description = "科目id")
        private Long accountId;
        @Schema(description = "账号编码")
        private String accountCode;
        @Schema(description = "账号名称")
        private String accountName;
        @Schema(description = "summary")
        private String summary;
        @Schema(description = "debit")
        private BigDecimal debit;
        @Schema(description = "credit")
        private BigDecimal credit;
        @Schema(description = "门店id")
        private Long storeId;
        @Schema(description = "商品id")
        private Long productId;
    }
}
