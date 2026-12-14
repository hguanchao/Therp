package com.th.erp.biz.replenishment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.replenishment.entity.ReplenishmentRequestLine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 补货申请明细数据访问
 */
@Mapper
public interface ReplenishmentRequestLineMapper extends BaseMapper<ReplenishmentRequestLine> {

    int deleteByRequestId(@Param("requestId") Long requestId);

    List<ReplenishmentRequestLine> listByRequestId(@Param("requestId") Long requestId);
}
