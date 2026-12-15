package com.th.erp.biz.settlement.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.settlement.dto.query.SettlementQuery;
import com.th.erp.api.settlement.entity.DailySettlement;
import com.th.erp.api.settlement.vo.DailySettlementVO;
import com.th.erp.biz.platform.service.QueryScopeSupport;

/**
 * 日结查询与展示转换
 */
public class SettlementWrapper extends BaseEntityWrapper<DailySettlement, DailySettlementVO> {

    public static SettlementWrapper build() {
        return new SettlementWrapper();
    }

    @Override
    public DailySettlementVO vo(DailySettlement entity) {
        return BeanUtil.copy(entity, DailySettlementVO.class);
    }

    public LambdaQueryWrapper<DailySettlement> lambda(SettlementQuery query) {
        return QueryScopeSupport.apply(Wrappers.<DailySettlement>lambdaQuery(), query,
                        DailySettlement::getCompanyId, DailySettlement::getStoreId, DailySettlement::getCreateUser)
                .eq(ObjUtil.isNotEmpty(query.getCompanyId()), DailySettlement::getCompanyId, query.getCompanyId())
                .eq(ObjUtil.isNotEmpty(query.getStoreId()), DailySettlement::getStoreId, query.getStoreId())
                .eq(ObjUtil.isNotEmpty(query.getStatus()), DailySettlement::getStatus, query.getStatus())
                .ge(ObjUtil.isNotEmpty(query.getStartDate()), DailySettlement::getBizDate, query.getStartDate())
                .le(ObjUtil.isNotEmpty(query.getEndDate()), DailySettlement::getBizDate, query.getEndDate())
                .orderByDesc(DailySettlement::getBizDate);
    }
}
