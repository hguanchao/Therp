package com.th.erp.biz.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.finance.entity.FinPeriod;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FinPeriodMapper extends BaseMapper<FinPeriod> {

    int insertIfAbsent(@Param("period") FinPeriod period);
}
