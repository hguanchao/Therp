package com.th.erp.biz.finance.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import com.th.erp.api.finance.dto.query.FinPeriodQuery;
import com.th.erp.api.finance.entity.FinPeriod;
import com.th.erp.api.finance.vo.FinPeriodVO;

/**
 * 会计期间服务
 */
public interface IFinPeriodService extends IService<FinPeriod> {

    IPage<FinPeriodVO> pageList(FinPeriodQuery query);

    FinPeriodVO open(Long companyId, String period);

    FinPeriodVO close(Long companyId, String period);
}
