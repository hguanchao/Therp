package com.th.erp.biz.finance.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import com.th.erp.api.finance.dto.query.FinVoucherQuery;
import com.th.erp.api.finance.entity.FinVoucher;
import com.th.erp.api.finance.vo.FinVoucherVO;

/**
 * 会计凭证查询与操作服务
 */
public interface IFinVoucherService extends IService<FinVoucher> {

    IPage<FinVoucherVO> pageList(FinVoucherQuery query);

    FinVoucherVO detail(Long id);

    FinVoucherVO post(Long id);

    FinVoucherVO reverse(Long id, String reason);
}
