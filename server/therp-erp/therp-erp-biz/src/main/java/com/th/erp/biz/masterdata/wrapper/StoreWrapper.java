package com.th.erp.biz.masterdata.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.masterdata.dto.query.StoreQuery;
import com.th.erp.api.masterdata.entity.Store;
import com.th.erp.api.masterdata.vo.StoreVO;

/**
 * 门店查询与展示转换
 */
public class StoreWrapper extends BaseEntityWrapper<Store, StoreVO> {

    public static StoreWrapper build() {
        return new StoreWrapper();
    }

    @Override
    public StoreVO vo(Store entity) {
        return BeanUtil.copy(entity, StoreVO.class);
    }

    public LambdaQueryWrapper<Store> lambda(StoreQuery query) {
        Long companyId = query.getCompanyId();
        Long regionId = query.getRegionId();
        String code = query.getCode();
        String name = query.getName();
        Integer status = query.getStatus();
        return Wrappers.<Store>lambdaQuery()
                .in(CollUtil.isNotEmpty(query.getAllowedCompanyIds()),
                        Store::getCompanyId, query.getAllowedCompanyIds())
                .in(CollUtil.isNotEmpty(query.getAllowedStoreIds()),
                        Store::getId, query.getAllowedStoreIds())
                .eq(ObjUtil.isNotEmpty(companyId), Store::getCompanyId, companyId)
                .eq(ObjUtil.isNotEmpty(regionId), Store::getRegionId, regionId)
                .like(StrUtil.isNotBlank(code), Store::getCode, code)
                .like(StrUtil.isNotBlank(name), Store::getName, name)
                .eq(ObjUtil.isNotEmpty(status), Store::getStatus, status)
                .orderByDesc(Store::getCreateTime);
    }
}
