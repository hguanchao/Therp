package com.th.erp.api.platform.dto.query;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import com.th.common.jdbc.provider.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 审计日志查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "AuditLog")
public class AuditLogQuery extends Query {

    @Schema(description = "公司id")
    private Long companyId;

    @Schema(description = "门店id")
    private Long storeId;

    @Schema(description = "用户id")
    private Long userId;

    @Schema(description = "biz类型")
    private Integer bizType;

    @Schema(description = "业务id")
    private Long bizId;

    @Schema(description = "业务单号（模糊查询）")
    private String bizNo;

    @Schema(description = "action")
    private Integer action;

    @Schema(description = "开始时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date startTime;

    @Schema(description = "结束时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date endTime;
}
