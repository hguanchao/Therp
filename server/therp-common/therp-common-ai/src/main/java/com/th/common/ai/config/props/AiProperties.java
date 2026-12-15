package com.th.common.ai.config.props;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "therp.ai")
public class AiProperties {

    /**
     * 是否启用
     */
    private boolean enable = true;

    /**
     * 系统提示词
     */
    private String systemPrompt = "你是一名服务连锁零售企业的 ERP 智能助手，负责采购、库存、销售、财务和报表相关的数据处理、查询分析和业务单据处理工作。";
}
