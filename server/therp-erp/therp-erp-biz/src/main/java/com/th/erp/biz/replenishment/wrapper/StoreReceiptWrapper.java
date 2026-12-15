package com.th.erp.biz.replenishment.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.replenishment.dto.query.StoreReceiptQuery;
import com.th.erp.api.replenishment.entity.StoreReceipt;
import com.th.erp.api.replenishment.vo.StoreReceiptVO;
import com.th.erp.biz.platform.service.QueryScopeSupport;

public class StoreReceiptWrapper extends BaseEntityWrapper<StoreReceipt, StoreReceiptVO> {

    public static StoreReceiptWrapper build() {
        return new StoreReceiptWrapper();
    }

    @Override
    public StoreReceiptVO vo(StoreReceipt entity) {
        return BeanUtil.copy(entity, StoreReceiptVO.class);
    }

    public LambdaQueryWrapper<StoreReceipt> lambda(StoreReceiptQuery query) {
        return QueryScopeSupport.apply(Wrappers.<StoreReceipt>lambdaQuery(), query,
                        StoreReceipt::getCompanyId, StoreReceipt::getStoreId, StoreReceipt::getCreateUser)
                .eq(ObjUtil.isNotEmpty(query.getCompanyId()), StoreReceipt::getCompanyId, query.getCompanyId())
                .eq(ObjUtil.isNotEmpty(query.getStoreId()), StoreReceipt::getStoreId, query.getStoreId())
                .eq(ObjUtil.isNotEmpty(query.getTransferId()), StoreReceipt::getTransferId, query.getTransferId())
                .like(StrUtil.isNotBlank(query.getReceiptNo()), StoreReceipt::getReceiptNo, query.getReceiptNo())
                .eq(ObjUtil.isNotEmpty(query.getStatus()), StoreReceipt::getStatus, query.getStatus())
                .ge(ObjUtil.isNotEmpty(query.getStartDate()), StoreReceipt::getReceiptDate, query.getStartDate())
                .le(ObjUtil.isNotEmpty(query.getEndDate()), StoreReceipt::getReceiptDate, query.getEndDate())
                .orderByDesc(StoreReceipt::getCreateTime);
    }
}
