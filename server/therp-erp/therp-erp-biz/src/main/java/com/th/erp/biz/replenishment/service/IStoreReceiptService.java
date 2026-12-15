package com.th.erp.biz.replenishment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import jakarta.servlet.http.HttpServletResponse;
import com.th.erp.api.replenishment.dto.StoreReceiptDTO;
import com.th.erp.api.replenishment.dto.StoreReceiptDiffApproveDTO;
import com.th.erp.api.replenishment.dto.query.StoreReceiptQuery;
import com.th.erp.api.replenishment.entity.StoreReceipt;
import com.th.erp.api.replenishment.vo.StoreReceiptVO;
import java.io.IOException;

public interface IStoreReceiptService extends IService<StoreReceipt> {

    IPage<StoreReceiptVO> pageList(StoreReceiptQuery query);

    void export(StoreReceiptQuery query, HttpServletResponse response) throws IOException;

    StoreReceiptVO detail(Long id);

    StoreReceiptVO save(StoreReceiptDTO body);

    StoreReceiptVO confirm(Long id);

    StoreReceiptVO approveDiff(Long id, StoreReceiptDiffApproveDTO body);
}
