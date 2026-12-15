package com.th.erp.biz.procurement.wrapper;

import com.th.common.core.utils.BeanUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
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
}
