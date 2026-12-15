package com.th.erp.api.ai.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * AI 建议采纳、拒绝及评分反馈
 */
@Data
@TableName("ai_feedback")
@EqualsAndHashCode(callSuper = true)
public class AiFeedback extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * AI建议id
     */
    private Long suggestionId;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 反馈动作 1=采纳 2=拒绝 3=评分
     */
    private Integer action;

    /**
     * 原因或说明
     */
    private String reason;

    /**
     * 反馈评分 1~5
     */
    private Integer score;
}
