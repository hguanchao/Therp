package com.th.erp.api.finance.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import lombok.Data;

import java.util.Date;

/**
 * 记账规则展示对象
 */
@Data
public class FinRuleVO {

    private Long id;
    private Long companyId;
    private Integer bizType;
    private Long debitAccountId;
    private Long creditAccountId;
    private Integer status;
    private String remark;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}
