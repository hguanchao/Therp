package com.th.erp.biz.masterdata.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.masterdata.dto.query.StoreProductQuery;
import com.th.erp.api.masterdata.entity.StoreProduct;
import com.th.erp.api.masterdata.vo.StoreProductVO;
import com.th.erp.biz.platform.service.QueryScopeSupport;

/**
 * 门店商品查询与展示转换
 */
public class StoreProductWrapper extends BaseEntityWrapper<StoreProduct, StoreProductVO> {

    public static StoreProductWrapper build() {
        return new StoreProductWrapper();
    }

    @Override
    public StoreProductVO vo(StoreProduct entity) {
        return BeanUtil.copy(entity, StoreProductVO.class);
    }

    public LambdaQueryWrapper<StoreProduct> lambda(StoreProductQuery query) {
        Long companyId = query.getCompanyId();
        Long storeId = query.getStoreId();
        Long productId = query.getProductId();
        Integer status = query.getStatus();
        return QueryScopeSupport.apply(Wrappers.<StoreProduct>lambdaQuery(), query,
                        StoreProduct::getCompanyId, StoreProduct::getStoreId, StoreProduct::getCreateUser)
                .eq(ObjUtil.isNotEmpty(companyId), StoreProduct::getCompanyId, companyId)
                .eq(ObjUtil.isNotEmpty(storeId), StoreProduct::getStoreId, storeId)
                .eq(ObjUtil.isNotEmpty(productId), StoreProduct::getProductId, productId)
                .eq(ObjUtil.isNotEmpty(status), StoreProduct::getStatus, status)
                .orderByDesc(StoreProduct::getCreateTime);
    }
}
