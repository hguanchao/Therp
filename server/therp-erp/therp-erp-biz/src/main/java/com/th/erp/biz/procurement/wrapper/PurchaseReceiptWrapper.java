package com.th.erp.biz.procurement.wrapper;

import com.th.common.core.utils.BeanUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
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
}
