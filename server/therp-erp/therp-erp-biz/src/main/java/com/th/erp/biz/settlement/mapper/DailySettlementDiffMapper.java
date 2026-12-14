package com.th.erp.biz.settlement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.settlement.entity.DailySettlementDiff;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DailySettlementDiffMapper extends BaseMapper<DailySettlementDiff> {

    @Delete("DELETE FROM set_daily_diff WHERE daily_id = #{dailyId}")
    int deleteByDailyId(@Param("dailyId") Long dailyId);
}
