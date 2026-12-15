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
@Schema(description = "Fin凭证")
public class FinVoucherQuery extends Query {

    @Schema(description = "公司id")
    private Long companyId;
    @Schema(description = "voucher编号")
    private String voucherNo;
    @Schema(description = "period")
    private String period;
    @Schema(description = "source类型")
    private Integer sourceType;
    @Schema(description = "sourceid")
    private Long sourceId;
    @Schema(description = "状态")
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
