package com.th.erp.api.ai.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * AI 调用日志
 */
@Data
@TableName("ai_call_log")
@EqualsAndHashCode(callSuper = true)
public class AiCallLog extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long userId;
    private Integer scene;
    private String modelCode;
    private String promptVersion;
    private Integer bizType;
    private Long bizId;
    private String requestSummary;
    private String responseSummary;
    private Integer status;
    private Integer latencyMs;
    private Integer tokenIn;
    private Integer tokenOut;
    private String errorCode;
    private String traceId;
}
