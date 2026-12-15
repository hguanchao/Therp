package com.th.erp.biz.masterdata.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.masterdata.dto.query.PriceChangeQuery;
import com.th.erp.api.masterdata.entity.PriceChange;
import com.th.erp.api.masterdata.vo.PriceChangeVO;
import com.th.erp.biz.platform.service.QueryScopeSupport;

/**
 * 调价申请查询与展示转换
 */
public class PriceChangeWrapper extends BaseEntityWrapper<PriceChange, PriceChangeVO> {

    public static PriceChangeWrapper build() {
        return new PriceChangeWrapper();
    }

    @Override
    public PriceChangeVO vo(PriceChange entity) {
        return BeanUtil.copy(entity, PriceChangeVO.class);
    }

    public LambdaQueryWrapper<PriceChange> lambda(PriceChangeQuery query) {
        return QueryScopeSupport.apply(Wrappers.<PriceChange>lambdaQuery(), query,
                        PriceChange::getCompanyId, PriceChange::getStoreId, PriceChange::getCreateUser)
                .eq(ObjUtil.isNotEmpty(query.getCompanyId()), PriceChange::getCompanyId, query.getCompanyId())
                .eq(ObjUtil.isNotEmpty(query.getStoreId()), PriceChange::getStoreId, query.getStoreId())
                .eq(ObjUtil.isNotEmpty(query.getProductId()), PriceChange::getProductId, query.getProductId())
                .eq(ObjUtil.isNotEmpty(query.getStatus()), PriceChange::getStatus, query.getStatus())
                .ge(query.getStartTime() != null, PriceChange::getCreateTime, query.getStartTime())
                .le(query.getEndTime() != null, PriceChange::getCreateTime, query.getEndTime())
                .orderByDesc(PriceChange::getId);
    }
}
