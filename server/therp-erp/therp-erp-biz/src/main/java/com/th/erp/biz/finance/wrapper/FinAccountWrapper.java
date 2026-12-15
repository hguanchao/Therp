package com.th.erp.biz.finance.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.finance.dto.query.FinAccountQuery;
import com.th.erp.api.finance.entity.FinAccount;
import com.th.erp.api.finance.vo.FinAccountVO;
import com.th.erp.biz.platform.service.QueryScopeSupport;

/**
 * 会计科目查询与展示转换
 */
public class FinAccountWrapper extends BaseEntityWrapper<FinAccount, FinAccountVO> {

    public static FinAccountWrapper build() {
        return new FinAccountWrapper();
    }

    @Override
    public FinAccountVO vo(FinAccount entity) {
        return BeanUtil.copy(entity, FinAccountVO.class);
    }

    public LambdaQueryWrapper<FinAccount> lambda(FinAccountQuery query) {
        return QueryScopeSupport.apply(Wrappers.<FinAccount>lambdaQuery(), query,
                        FinAccount::getCompanyId, null, FinAccount::getCreateUser)
                .eq(ObjUtil.isNotEmpty(query.getCompanyId()), FinAccount::getCompanyId, query.getCompanyId())
                .like(StrUtil.isNotBlank(query.getCode()), FinAccount::getCode, query.getCode())
                .like(StrUtil.isNotBlank(query.getName()), FinAccount::getName, query.getName())
                .eq(ObjUtil.isNotEmpty(query.getCategory()), FinAccount::getCategory, query.getCategory())
                .eq(ObjUtil.isNotEmpty(query.getStatus()), FinAccount::getStatus, query.getStatus())
                .orderByAsc(FinAccount::getCode);
    }
}
