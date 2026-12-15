package com.th.erp.api.ai.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * AI 建议反馈
 */
@Data
@TableName("ai_feedback")
@EqualsAndHashCode(callSuper = true)
public class AiFeedback extends BaseEntity implements Serializable {

    /**
     * 数据id
     */
    @TableId
    private Long id;

    /**
     * 建议id
     */
    private Long suggestionId;
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 动作
     */
    private Integer action;
    /**
     * 原因
     */
    private String reason;
    /**
     * 评分
     */
    private Integer score;
}
