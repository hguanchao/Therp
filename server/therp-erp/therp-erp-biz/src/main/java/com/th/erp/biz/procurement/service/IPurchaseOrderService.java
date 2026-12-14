package com.th.erp.biz.procurement.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import jakarta.servlet.http.HttpServletResponse;
import com.th.erp.api.procurement.dto.PurchaseOrderDTO;
import com.th.erp.api.procurement.dto.query.PurchaseOrderQuery;
import com.th.erp.api.procurement.entity.PurchaseOrder;
import com.th.erp.api.procurement.vo.PurchaseOrderVO;
import java.io.IOException;

/**
 * 采购订单服务
 */
public interface IPurchaseOrderService extends IService<PurchaseOrder> {

    IPage<PurchaseOrderVO> pageList(PurchaseOrderQuery query);

    void export(PurchaseOrderQuery query, HttpServletResponse response) throws IOException;

    PurchaseOrderVO detail(Long id);

    PurchaseOrderVO save(PurchaseOrderDTO body);

    PurchaseOrderVO submit(Long id);

    PurchaseOrderVO approve(Long id);

    PurchaseOrderVO cancel(Long id);
}
