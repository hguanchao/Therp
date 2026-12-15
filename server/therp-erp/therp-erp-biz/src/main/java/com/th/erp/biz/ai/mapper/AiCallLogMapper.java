package com.th.erp.biz.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.ai.entity.AiCallLog;
import org.apache.ibatis.annotations.Mapper;

import java.math.BigDecimal;

@Mapper
public interface AiCallLogMapper extends BaseMapper<AiCallLog> {

    BigDecimal averageLatency();
}
