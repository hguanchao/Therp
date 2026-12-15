package com.th.erp.api.ai.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import com.th.erp.api.common.typehandler.JsonbTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * AI 建议、草稿和只读查询结果
 */
@Data
@TableName("ai_suggestion")
@EqualsAndHashCode(callSuper = true)
public class AiSuggestion extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * AI场景 1=收货识别 2=补货建议 3=日结异常 4=报表问数 5=凭证建议
     */
    private Integer scene;

    /**
     * 业务类型码
     */
    private Integer bizType;

    /**
     * 业务单据ID
     */
    private Long bizId;

    /**
     * AI建议、草稿或查询结果JSON
     */
    @TableField(typeHandler = JsonbTypeHandler.class)
    private String suggestionJson;

    /**
     * 置信度
     */
    private BigDecimal confidence;

    /**
     * 建议状态 1=待处理 2=已采纳 3=已拒绝 4=已过期
     */
    private Integer status;

    /**
     * 建议采纳人ID
     */
    private Long acceptedBy;

    /**
     * 建议采纳时间
     */
    private Date acceptedAt;

    /**
     * 过期时间
     */
    private Date expiresAt;
}
