package com.th.erp.biz.finance.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.finance.dto.query.FinRuleQuery;
import com.th.erp.api.finance.entity.FinRule;
import com.th.erp.api.finance.vo.FinRuleVO;
import com.th.erp.biz.platform.service.QueryScopeSupport;

/**
 * 记账规则查询与展示转换
 */
public class FinRuleWrapper extends BaseEntityWrapper<FinRule, FinRuleVO> {

    public static FinRuleWrapper build() {
        return new FinRuleWrapper();
    }

    @Override
    public FinRuleVO vo(FinRule entity) {
        return BeanUtil.copy(entity, FinRuleVO.class);
    }

    public LambdaQueryWrapper<FinRule> lambda(FinRuleQuery query) {
        return QueryScopeSupport.apply(Wrappers.<FinRule>lambdaQuery(), query,
                        FinRule::getCompanyId, null, FinRule::getCreateUser)
                .eq(ObjUtil.isNotEmpty(query.getCompanyId()), FinRule::getCompanyId, query.getCompanyId())
                .eq(ObjUtil.isNotEmpty(query.getBizType()), FinRule::getBizType, query.getBizType())
                .eq(ObjUtil.isNotEmpty(query.getStatus()), FinRule::getStatus, query.getStatus())
                .orderByAsc(FinRule::getBizType);
    }
}
