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
@Schema(description = "会计凭证")
public class FinVoucherVO {

    @Schema(description = "主键id")
    private Long id;
    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "会计凭证号")
    private String voucherNo;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "凭证日期")
    private Date voucherDate;

    @Schema(description = "会计期间")
    private String period;
    @Schema(description = "来源类型 1=采购收货 2=日结 3=凭证红冲")
    private Integer sourceType;
    @Schema(description = "来源业务单据id")
    private Long sourceId;
    @Schema(description = "凭证状态 1=草稿 2=已过账 3=已红冲 4=已取消")
    private Integer status;
    @Schema(description = "借方合计金额")
    private BigDecimal totalDebit;
    @Schema(description = "贷方合计金额")
    private BigDecimal totalCredit;
    @Schema(description = "过账或记账时间")
    private Date postedAt;
    @Schema(description = "过账或记账人ID")
    private Long postedBy;
    @Schema(description = "被当前红字凭证冲销的原凭证id")
    private Long reversedVoucherId;
    @Schema(description = "创建时间")
    private Date createTime;
    @Schema(description = "明细列表")
    private List<Line> lines;

    @Data
    @Schema(description = "会计凭证借贷分录")
    public static class Line {
        @Schema(description = "主键id")
        private Long id;
        @Schema(description = "单据行号")
        private Integer lineNo;
        @Schema(description = "会计科目id")
        private Long accountId;
        @Schema(description = "账号编码")
        private String accountCode;
        @Schema(description = "账号名称")
        private String accountName;
        @Schema(description = "业务摘要或凭证分录摘要")
        private String summary;
        @Schema(description = "借方金额")
        private BigDecimal debit;
        @Schema(description = "贷方金额")
        private BigDecimal credit;
        @Schema(description = "门店id")
        private Long storeId;
        @Schema(description = "商品id")
        private Long productId;
    }
}
