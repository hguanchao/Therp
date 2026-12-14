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
public class AuditLogVO implements Serializable {

    private Long id;

    private Long companyId;

    private Long storeId;

    private Long userId;

    private Integer bizType;

    private Long bizId;

    private Integer action;

    private String beforeJson;

    private String afterJson;

    private String ip;

    private String userAgent;

    private String requestId;

    private String traceId;

    @Schema(description = "操作时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}
