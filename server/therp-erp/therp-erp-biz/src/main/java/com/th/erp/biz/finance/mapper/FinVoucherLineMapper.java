package com.th.erp.biz.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.finance.entity.FinVoucherLine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FinVoucherLineMapper extends BaseMapper<FinVoucherLine> {

    List<FinVoucherLine> listByVoucherId(@Param("voucherId") Long voucherId);

    List<Long> listVoucherIdsByAccountId(@Param("accountId") Long accountId);

    long countByAccountIds(@Param("accountIds") List<Long> accountIds);
}
