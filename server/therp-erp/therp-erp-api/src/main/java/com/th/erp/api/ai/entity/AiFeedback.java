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

    @TableId
    private Long id;

    private Long suggestionId;
    private Long userId;
    private Integer action;
    private String reason;
    private Integer score;
}
