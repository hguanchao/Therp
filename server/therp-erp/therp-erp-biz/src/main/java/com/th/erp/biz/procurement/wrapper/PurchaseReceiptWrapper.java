package com.th.erp.biz.procurement.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.procurement.dto.query.PurchaseReceiptQuery;
import com.th.erp.api.procurement.entity.PurchaseReceipt;
import com.th.erp.api.procurement.vo.PurchaseReceiptVO;

/**
 * 采购收货单查询与展示转换
 */
public class PurchaseReceiptWrapper extends BaseEntityWrapper<PurchaseReceipt, PurchaseReceiptVO> {

    public static PurchaseReceiptWrapper build() {
        return new PurchaseReceiptWrapper();
    }

    @Override
    public PurchaseReceiptVO vo(PurchaseReceipt entity) {
        return BeanUtil.copy(entity, PurchaseReceiptVO.class);
    }

    public LambdaQueryWrapper<PurchaseReceipt> lambda(PurchaseReceiptQuery query) {
        return Wrappers.<PurchaseReceipt>lambdaQuery()
                .in(CollUtil.isNotEmpty(query.getAllowedCompanyIds()),
                        PurchaseReceipt::getCompanyId, query.getAllowedCompanyIds())
                .eq(ObjUtil.isNotEmpty(query.getCompanyId()), PurchaseReceipt::getCompanyId, query.getCompanyId())
                .eq(ObjUtil.isNotEmpty(query.getOrderId()), PurchaseReceipt::getOrderId, query.getOrderId())
                .eq(ObjUtil.isNotEmpty(query.getSupplierId()), PurchaseReceipt::getSupplierId, query.getSupplierId())
                .eq(ObjUtil.isNotEmpty(query.getWarehouseId()), PurchaseReceipt::getWarehouseId, query.getWarehouseId())
                .exists(ObjUtil.isNotEmpty(query.getProductId()),
                        "SELECT 1 FROM pur_receipt_line l WHERE l.receipt_id = pur_receipt.id AND l.product_id = {0} AND l.is_deleted = 0",
                        query.getProductId())
                .like(StrUtil.isNotBlank(query.getReceiptNo()), PurchaseReceipt::getReceiptNo, query.getReceiptNo())
                .eq(ObjUtil.isNotEmpty(query.getStatus()), PurchaseReceipt::getStatus, query.getStatus())
                .ge(ObjUtil.isNotEmpty(query.getStartDate()), PurchaseReceipt::getReceiptDate, query.getStartDate())
                .le(ObjUtil.isNotEmpty(query.getEndDate()), PurchaseReceipt::getReceiptDate, query.getEndDate())
                .orderByDesc(PurchaseReceipt::getCreateTime);
    }
}
