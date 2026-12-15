package com.th.erp.biz.masterdata.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.masterdata.dto.query.WarehouseQuery;
import com.th.erp.api.masterdata.entity.Warehouse;
import com.th.erp.api.masterdata.vo.WarehouseVO;
import com.th.erp.biz.platform.service.QueryScopeSupport;

/**
 * 仓库查询与展示转换
 */
public class WarehouseWrapper extends BaseEntityWrapper<Warehouse, WarehouseVO> {

    public static WarehouseWrapper build() {
        return new WarehouseWrapper();
    }

    @Override
    public WarehouseVO vo(Warehouse entity) {
        return BeanUtil.copy(entity, WarehouseVO.class);
    }

    public LambdaQueryWrapper<Warehouse> lambda(WarehouseQuery query) {
        Long companyId = query.getCompanyId();
        Long storeId = query.getStoreId();
        String code = query.getCode();
        String name = query.getName();
        Integer warehouseType = query.getWarehouseType();
        Integer status = query.getStatus();
        return QueryScopeSupport.apply(Wrappers.<Warehouse>lambdaQuery(), query,
                        Warehouse::getCompanyId, Warehouse::getStoreId, Warehouse::getCreateUser)
                .eq(ObjUtil.isNotEmpty(companyId), Warehouse::getCompanyId, companyId)
                .eq(ObjUtil.isNotEmpty(storeId), Warehouse::getStoreId, storeId)
                .like(StrUtil.isNotBlank(code), Warehouse::getCode, code)
                .like(StrUtil.isNotBlank(name), Warehouse::getName, name)
                .eq(ObjUtil.isNotEmpty(warehouseType), Warehouse::getWarehouseType, warehouseType)
                .eq(ObjUtil.isNotEmpty(status), Warehouse::getStatus, status)
                .orderByDesc(Warehouse::getCreateTime);
    }
}
