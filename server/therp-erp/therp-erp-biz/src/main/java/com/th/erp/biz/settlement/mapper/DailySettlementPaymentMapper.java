package com.th.erp.biz.settlement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.settlement.entity.DailySettlementPayment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DailySettlementPaymentMapper extends BaseMapper<DailySettlementPayment> {

    int deleteByDailyId(@Param("dailyId") Long dailyId);

    List<DailySettlementPayment> listByDailyId(@Param("dailyId") Long dailyId);
}
