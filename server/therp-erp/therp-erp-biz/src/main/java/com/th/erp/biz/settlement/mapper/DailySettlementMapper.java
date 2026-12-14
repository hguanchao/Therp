package com.th.erp.biz.settlement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.settlement.entity.DailySettlement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DailySettlementMapper extends BaseMapper<DailySettlement> {

    @Select("SELECT * FROM set_daily WHERE id = #{id} AND is_deleted = 0 FOR UPDATE")
    DailySettlement selectForUpdate(@Param("id") Long id);
}
