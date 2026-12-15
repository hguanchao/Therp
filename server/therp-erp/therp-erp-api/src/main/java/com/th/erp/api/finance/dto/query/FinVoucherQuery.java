package com.th.erp.api.finance.dto.query;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import com.th.common.jdbc.provider.Query;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 会计凭证查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "会计凭证")
public class FinVoucherQuery extends Query {

    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "会计凭证号")
    private String voucherNo;
    @Schema(description = "会计期间")
    private String period;
    @Schema(description = "来源类型 1=采购收货 2=日结 3=凭证红冲")
    private Integer sourceType;
    @Schema(description = "来源业务单据id")
    private Long sourceId;
    @Schema(description = "凭证状态 1=草稿 2=已过账 3=已红冲 4=已取消")
    private Integer status;
    @Schema(description = "科目id")
    private Long accountId;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "开始日期")
    private Date startDate;

    @JsonFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @DateTimeFormat(pattern = DateUtil.NORM_DATE_PATTERN)
    @Schema(description = "结束日期")
    private Date endDate;
}
