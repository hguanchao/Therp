package com.th.erp.biz.masterdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.masterdata.entity.PriceChange;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 调价申请数据访问
 */
@Mapper
public interface PriceChangeMapper extends BaseMapper<PriceChange> {

    @Select("""
            SELECT *
            FROM md_price_change
            WHERE id = #{id}
              AND is_deleted = 0
            FOR UPDATE
            """)
    PriceChange selectForUpdate(@Param("id") Long id);
}
