package com.th.erp.biz.settlement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.settlement.entity.DailySettlementPayment;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DailySettlementPaymentMapper extends BaseMapper<DailySettlementPayment> {

    @Delete("DELETE FROM set_daily_payment WHERE daily_id = #{dailyId}")
    int deleteByDailyId(@Param("dailyId") Long dailyId);
}
