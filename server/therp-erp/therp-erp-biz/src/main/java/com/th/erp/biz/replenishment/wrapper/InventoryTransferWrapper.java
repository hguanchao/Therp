package com.th.erp.biz.replenishment.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.replenishment.dto.query.InventoryTransferQuery;
import com.th.erp.api.replenishment.entity.InventoryTransfer;
import com.th.erp.api.replenishment.vo.InventoryTransferVO;

public class InventoryTransferWrapper extends BaseEntityWrapper<InventoryTransfer, InventoryTransferVO> {

    public static InventoryTransferWrapper build() {
        return new InventoryTransferWrapper();
    }

    @Override
    public InventoryTransferVO vo(InventoryTransfer entity) {
        return BeanUtil.copy(entity, InventoryTransferVO.class);
    }

    public LambdaQueryWrapper<InventoryTransfer> lambda(InventoryTransferQuery query) {
        return Wrappers.<InventoryTransfer>lambdaQuery()
                .in(CollUtil.isNotEmpty(query.getAllowedStoreIds()),
                        InventoryTransfer::getToStoreId, query.getAllowedStoreIds())
                .eq(ObjUtil.isNotEmpty(query.getCompanyId()), InventoryTransfer::getCompanyId, query.getCompanyId())
                .eq(ObjUtil.isNotEmpty(query.getStoreId()), InventoryTransfer::getToStoreId, query.getStoreId())
                .eq(ObjUtil.isNotEmpty(query.getRequestId()), InventoryTransfer::getRequestId, query.getRequestId())
                .like(StrUtil.isNotBlank(query.getTransferNo()), InventoryTransfer::getTransferNo, query.getTransferNo())
                .eq(ObjUtil.isNotEmpty(query.getStatus()), InventoryTransfer::getStatus, query.getStatus())
                .ge(ObjUtil.isNotEmpty(query.getStartDate()), InventoryTransfer::getShipDate, query.getStartDate())
                .le(ObjUtil.isNotEmpty(query.getEndDate()), InventoryTransfer::getShipDate, query.getEndDate())
                .orderByDesc(InventoryTransfer::getCreateTime);
    }
}
