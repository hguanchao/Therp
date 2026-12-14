package com.th.erp.biz.masterdata.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import com.th.erp.api.masterdata.dto.PriceChangeDTO;
import com.th.erp.api.masterdata.dto.query.PriceChangeQuery;
import com.th.erp.api.masterdata.entity.PriceChange;
import com.th.erp.api.masterdata.vo.PriceChangeVO;

/**
 * 门店商品调价服务
 */
public interface IPriceChangeService extends IService<PriceChange> {

    IPage<PriceChangeVO> pageList(PriceChangeQuery query);

    PriceChangeVO detail(Long id);

    PriceChangeVO save(PriceChangeDTO body);

    PriceChangeVO submit(Long id);

    PriceChangeVO approve(Long id);

    PriceChangeVO reject(Long id);

    PriceChangeVO cancel(Long id);
}
