package com.th.erp.biz.retail.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.retail.dto.query.PosSaleQuery;
import com.th.erp.api.retail.entity.PosSale;
import com.th.erp.api.retail.vo.PosSaleVO;
import com.th.erp.biz.platform.service.QueryScopeSupport;

/**
 * POS 销售查询与展示转换
 */
public class PosSaleWrapper extends BaseEntityWrapper<PosSale, PosSaleVO> {

    public static PosSaleWrapper build() {
        return new PosSaleWrapper();
    }

    @Override
    public PosSaleVO vo(PosSale entity) {
        PosSaleVO vo = BeanUtil.copy(entity, PosSaleVO.class);
        vo.setCashierId(entity.getCreateUser());
        return vo;
    }

    public LambdaQueryWrapper<PosSale> lambda(PosSaleQuery query) {
        return QueryScopeSupport.apply(Wrappers.<PosSale>lambdaQuery(), query,
                        PosSale::getCompanyId, PosSale::getStoreId, PosSale::getCreateUser)
                .eq(ObjUtil.isNotEmpty(query.getCompanyId()), PosSale::getCompanyId, query.getCompanyId())
                .eq(ObjUtil.isNotEmpty(query.getStoreId()), PosSale::getStoreId, query.getStoreId())
                .eq(ObjUtil.isNotEmpty(query.getShiftId()), PosSale::getShiftId, query.getShiftId())
                .eq(ObjUtil.isNotEmpty(query.getUserId()), PosSale::getCreateUser, query.getUserId())
                .like(StrUtil.isNotBlank(query.getSaleNo()), PosSale::getSaleNo, query.getSaleNo())
                .eq(StrUtil.isNotBlank(query.getClientSaleId()), PosSale::getClientSaleId, query.getClientSaleId())
                .eq(ObjUtil.isNotEmpty(query.getStatus()), PosSale::getStatus, query.getStatus())
                .eq(ObjUtil.isNotEmpty(query.getSaleType()), PosSale::getSaleType, query.getSaleType())
                .eq(ObjUtil.isNotEmpty(query.getSyncStatus()), PosSale::getSyncStatus, query.getSyncStatus())
                .ge(ObjUtil.isNotEmpty(query.getStartDate()), PosSale::getBizDate, query.getStartDate())
                .le(ObjUtil.isNotEmpty(query.getEndDate()), PosSale::getBizDate, query.getEndDate())
                .orderByDesc(PosSale::getCreateTime);
    }
}
