package com.th.erp.biz.finance.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import com.th.erp.api.finance.dto.FinAccountDTO;
import com.th.erp.api.finance.dto.query.FinAccountQuery;
import com.th.erp.api.finance.entity.FinAccount;
import com.th.erp.api.finance.vo.FinAccountVO;

import java.util.List;

/**
 * 会计科目服务
 */
public interface IFinAccountService extends IService<FinAccount> {

    IPage<FinAccountVO> pageList(FinAccountQuery query);

    List<FinAccountVO> listByCompany(Long companyId);

    FinAccountVO save(FinAccountDTO body);

    boolean deleted(List<Long> ids);

    void initDefaults(Long companyId);
}
