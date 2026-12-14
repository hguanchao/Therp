package com.th.erp.biz.procurement.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import jakarta.servlet.http.HttpServletResponse;
import com.th.erp.api.procurement.dto.PurchaseReceiptDTO;
import com.th.erp.api.procurement.dto.PurchaseReceiptReverseDTO;
import com.th.erp.api.procurement.dto.query.PurchaseReceiptQuery;
import com.th.erp.api.procurement.entity.PurchaseReceipt;
import com.th.erp.api.procurement.vo.PurchaseReceiptPostVO;
import com.th.erp.api.procurement.vo.PurchaseReceiptVO;
import java.io.IOException;

/**
 * 采购收货服务
 */
public interface IPurchaseReceiptService extends IService<PurchaseReceipt> {

    IPage<PurchaseReceiptVO> pageList(PurchaseReceiptQuery query);

    void export(PurchaseReceiptQuery query, HttpServletResponse response) throws IOException;

    PurchaseReceiptVO detail(Long id);

    PurchaseReceiptVO save(PurchaseReceiptDTO body);

    PurchaseReceiptPostVO post(Long id);

    PurchaseReceiptVO cancel(Long id);

    PurchaseReceiptVO reverse(Long id, PurchaseReceiptReverseDTO body);
}
