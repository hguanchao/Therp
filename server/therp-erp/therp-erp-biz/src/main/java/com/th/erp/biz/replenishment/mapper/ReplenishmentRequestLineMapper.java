package com.th.erp.biz.replenishment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.replenishment.entity.ReplenishmentRequestLine;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 补货申请明细数据访问
 */
@Mapper
public interface ReplenishmentRequestLineMapper extends BaseMapper<ReplenishmentRequestLine> {

    @Delete("DELETE FROM rpl_request_line WHERE request_id = #{requestId}")
    int deleteByRequestId(@Param("requestId") Long requestId);
}
