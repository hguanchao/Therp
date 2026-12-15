package com.th.erp.api.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.util.Date;

/**
 * 记账规则展示对象
 */
@Data
@Schema(description = "FinRule")
public class FinRuleVO {

    @Schema(description = "id")
    private Long id;
    @Schema(description = "公司id")
    private Long companyId;
    @Schema(description = "biz类型")
    private Integer bizType;
    @Schema(description = "debit账号id")
    private Long debitAccountId;
    @Schema(description = "credit账号id")
    private Long creditAccountId;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "备注")
    private String remark;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "创建时间")
    private Date createTime;
}
