package com.th.erp.api.ai.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * AI 模型和规则调用审计日志
 */
@Data
@TableName("ai_call_log")
@EqualsAndHashCode(callSuper = true)
public class AiCallLog extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * AI场景 1=收货识别 2=补货建议 3=日结异常 4=报表问数 5=凭证建议
     */
    private Integer scene;

    /**
     * 模型编码
     */
    private String modelCode;

    /**
     * 提示词版本
     */
    private String promptVersion;

    /**
     * 业务类型码
     */
    private Integer bizType;

    /**
     * 业务单据ID
     */
    private Long bizId;

    /**
     * AI请求摘要
     */
    private String requestSummary;

    /**
     * AI响应摘要
     */
    private String responseSummary;

    /**
     * 调用状态 1=成功 2=失败 3=超时 4=限流
     */
    private Integer status;

    /**
     * 调用耗时
     */
    private Integer latencyMs;

    /**
     * 输入Token数量
     */
    private Integer tokenIn;

    /**
     * 输出Token数量
     */
    private Integer tokenOut;

    /**
     * 错误码
     */
    private String errorCode;

    /**
     * 分布式链路ID
     */
    private String traceId;
}
