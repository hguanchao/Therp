package com.th.erp.biz.finance.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.finance.dto.query.FinPeriodQuery;
import com.th.erp.api.finance.entity.FinPeriod;
import com.th.erp.api.finance.vo.FinPeriodVO;
import com.th.erp.biz.platform.service.QueryScopeSupport;

/**
 * 会计期间查询与展示转换
 */
public class FinPeriodWrapper extends BaseEntityWrapper<FinPeriod, FinPeriodVO> {

    public static FinPeriodWrapper build() {
        return new FinPeriodWrapper();
    }

    @Override
    public FinPeriodVO vo(FinPeriod entity) {
        return BeanUtil.copy(entity, FinPeriodVO.class);
    }

    public LambdaQueryWrapper<FinPeriod> lambda(FinPeriodQuery query) {
        return QueryScopeSupport.apply(Wrappers.<FinPeriod>lambdaQuery(), query,
                        FinPeriod::getCompanyId, null, FinPeriod::getCreateUser)
                .eq(ObjUtil.isNotEmpty(query.getCompanyId()), FinPeriod::getCompanyId, query.getCompanyId())
                .eq(StrUtil.isNotBlank(query.getPeriod()), FinPeriod::getPeriod, query.getPeriod())
                .eq(ObjUtil.isNotEmpty(query.getStatus()), FinPeriod::getStatus, query.getStatus())
                .orderByDesc(FinPeriod::getPeriod);
    }
}
