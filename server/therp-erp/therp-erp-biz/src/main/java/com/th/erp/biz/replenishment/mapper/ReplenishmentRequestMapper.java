package com.th.erp.biz.replenishment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.replenishment.entity.ReplenishmentRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 补货申请数据访问
 */
@Mapper
public interface ReplenishmentRequestMapper extends BaseMapper<ReplenishmentRequest> {

    @Select("SELECT * FROM rpl_request WHERE id = #{id} AND is_deleted = 0 FOR UPDATE")
    ReplenishmentRequest selectForUpdate(@Param("id") Long id);
}
