package com.th.erp.api.platform.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 审计日志展示对象
 */
@Data
@Schema(description = "AuditLog")
public class AuditLogVO implements Serializable {

    @Schema(description = "id")
    private Long id;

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

    @Schema(description = "action")
    private Integer action;

    @Schema(description = "beforeJson")
    private String beforeJson;

    @Schema(description = "afterJson")
    private String afterJson;

    @Schema(description = "ip")
    private String ip;

    @Schema(description = "userAgent")
    private String userAgent;

    @Schema(description = "请求id")
    private String requestId;

    @Schema(description = "链路id")
    private String traceId;

    @Schema(description = "操作时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}
