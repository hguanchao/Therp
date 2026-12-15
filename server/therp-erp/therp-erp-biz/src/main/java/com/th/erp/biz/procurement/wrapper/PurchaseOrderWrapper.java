package com.th.erp.biz.procurement.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.procurement.dto.query.PurchaseOrderQuery;
import com.th.erp.api.procurement.entity.PurchaseOrder;
import com.th.erp.api.procurement.vo.PurchaseOrderVO;

/**
 * 采购订单查询与展示转换
 */
public class PurchaseOrderWrapper extends BaseEntityWrapper<PurchaseOrder, PurchaseOrderVO> {

    public static PurchaseOrderWrapper build() {
        return new PurchaseOrderWrapper();
    }

    @Override
    public PurchaseOrderVO vo(PurchaseOrder entity) {
        return BeanUtil.copy(entity, PurchaseOrderVO.class);
    }

    public LambdaQueryWrapper<PurchaseOrder> lambda(PurchaseOrderQuery query) {
        return Wrappers.<PurchaseOrder>lambdaQuery()
                .in(CollUtil.isNotEmpty(query.getAllowedCompanyIds()),
                        PurchaseOrder::getCompanyId, query.getAllowedCompanyIds())
                .eq(ObjUtil.isNotEmpty(query.getCompanyId()), PurchaseOrder::getCompanyId, query.getCompanyId())
                .eq(ObjUtil.isNotEmpty(query.getSupplierId()), PurchaseOrder::getSupplierId, query.getSupplierId())
                .eq(ObjUtil.isNotEmpty(query.getWarehouseId()), PurchaseOrder::getWarehouseId, query.getWarehouseId())
                .like(StrUtil.isNotBlank(query.getOrderNo()), PurchaseOrder::getOrderNo, query.getOrderNo())
                .eq(ObjUtil.isNotEmpty(query.getStatus()), PurchaseOrder::getStatus, query.getStatus())
                .ge(ObjUtil.isNotEmpty(query.getStartDate()), PurchaseOrder::getOrderDate, query.getStartDate())
                .le(ObjUtil.isNotEmpty(query.getEndDate()), PurchaseOrder::getOrderDate, query.getEndDate())
                .orderByDesc(PurchaseOrder::getCreateTime);
    }
}
