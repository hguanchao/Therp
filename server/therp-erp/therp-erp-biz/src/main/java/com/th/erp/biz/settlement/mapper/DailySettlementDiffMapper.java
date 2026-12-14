package com.th.erp.biz.settlement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.settlement.entity.DailySettlementDiff;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DailySettlementDiffMapper extends BaseMapper<DailySettlementDiff> {

    int deleteByDailyId(@Param("dailyId") Long dailyId);

    List<DailySettlementDiff> listPendingByDailyId(@Param("dailyId") Long dailyId);

    long countUnapprovedByDailyId(@Param("dailyId") Long dailyId);

    List<DailySettlementDiff> listByDailyId(@Param("dailyId") Long dailyId);
}
