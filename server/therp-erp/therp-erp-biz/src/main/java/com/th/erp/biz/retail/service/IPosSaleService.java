package com.th.erp.biz.retail.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import com.th.erp.api.retail.dto.PosReturnDTO;
import com.th.erp.api.retail.dto.PosSaleDTO;
import com.th.erp.api.retail.dto.query.PosProductQuery;
import com.th.erp.api.retail.dto.query.PosSaleQuery;
import com.th.erp.api.retail.dto.query.PosStockQuery;
import com.th.erp.api.retail.entity.PosSale;
import com.th.erp.api.retail.vo.PosProductVO;
import com.th.erp.api.retail.vo.PosSalePostVO;
import com.th.erp.api.retail.vo.PosSaleVO;
import com.th.erp.api.retail.vo.PosStockVO;

import java.util.List;

/**
 * POS 销售服务
 */
public interface IPosSaleService extends IService<PosSale> {

    List<PosProductVO> products(PosProductQuery query);

    List<PosStockVO> stock(PosStockQuery query);

    PosSalePostVO createSale(PosSaleDTO body, boolean offlineSync);

    PosSalePostVO createReturn(PosReturnDTO body, boolean offlineSync);

    IPage<PosSaleVO> pageList(PosSaleQuery query);

    PosSaleVO detail(Long id);

    PosSale findByClientSaleId(Long storeId, String clientSaleId);

    void recordConflict(PosSaleDTO body);

    void resolveConflict(Long id);

    void recordPrint(Long id);
}
