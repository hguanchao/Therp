package com.th.erp.biz.finance.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import com.th.erp.api.finance.dto.FinRuleDTO;
import com.th.erp.api.finance.dto.query.FinRuleQuery;
import com.th.erp.api.finance.entity.FinRule;
import com.th.erp.api.finance.vo.FinRuleVO;

import java.util.List;

/**
 * 记账规则服务
 */
public interface IFinRuleService extends IService<FinRule> {

    IPage<FinRuleVO> pageList(FinRuleQuery query);

    FinRuleVO save(FinRuleDTO body);

    boolean deleted(List<Long> ids);
}
