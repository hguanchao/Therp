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

    /**
     * 数据id
     */
    @TableId
    private Long id;

    /**
     * 用户id
     */
    private Long userId;
    /**
     * 场景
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
     * 业务类型
     */
    private Integer bizType;
    /**
     * 业务id
     */
    private Long bizId;
    /**
     * 请求摘要
     */
    private String requestSummary;
    /**
     * 响应摘要
     */
    private String responseSummary;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 耗时毫秒
     */
    private Integer latencyMs;
    /**
     * 输入token数
     */
    private Integer tokenIn;
    /**
     * 输出token数
     */
    private Integer tokenOut;
    /**
     * 错误码
     */
    private String errorCode;
    /**
     * 链路id
     */
    private String traceId;
}
