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
@Schema(description = "业务单据记账规则")
public class FinRuleVO {

    @Schema(description = "主键id")
    private Long id;
    @Schema(description = "所属公司id")
    private Long companyId;
    @Schema(description = "业务类型 1=采购入库 2=销售收入 3=销售成本 4=现金差异 5=支付渠道差异")
    private Integer bizType;
    @Schema(description = "借方会计科目id")
    private Long debitAccountId;
    @Schema(description = "贷方会计科目id")
    private Long creditAccountId;
    @Schema(description = "状态 0=停用 1=启用")
    private Integer status;
    @Schema(description = "备注")
    private String remark;

    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    @Schema(description = "创建时间")
    private Date createTime;
}
