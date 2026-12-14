package com.th.erp.biz.settlement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.settlement.entity.PaymentStatement;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PaymentStatementMapper extends BaseMapper<PaymentStatement> {
}
