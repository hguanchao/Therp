package com.th.erp.biz.retail.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.retail.entity.PosShift;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Date;

@Mapper
public interface PosShiftMapper extends BaseMapper<PosShift> {

    @Select("SELECT * FROM pos_shift WHERE id = #{id} AND is_deleted = 0 FOR UPDATE")
    PosShift selectForUpdate(@Param("id") Long id);

    @Select("""
            SELECT * FROM pos_shift
             WHERE store_id = #{storeId} AND user_id = #{userId}
               AND status = 1 AND is_deleted = 0
             ORDER BY opened_at DESC
             LIMIT 1
            """)
    PosShift selectOpen(@Param("storeId") Long storeId, @Param("userId") Long userId);

    @Select("""
            SELECT COUNT(*) FROM pos_shift
             WHERE store_id = #{storeId} AND status = 1 AND is_deleted = 0
            """)
    long countOpenByStore(@Param("storeId") Long storeId);

    @Update("""
            UPDATE pos_shift
               SET status = 3, update_time = now()
             WHERE store_id = #{storeId}
               AND status = 2
               AND is_deleted = 0
               AND opened_at::date = CAST(#{bizDate} AS date)
            """)
    int markSettled(@Param("storeId") Long storeId, @Param("bizDate") Date bizDate);

    @Update("""
            UPDATE pos_shift
               SET status = 2, update_time = now()
             WHERE store_id = #{storeId}
               AND status = 3
               AND is_deleted = 0
               AND opened_at::date = CAST(#{bizDate} AS date)
            """)
    int markClosed(@Param("storeId") Long storeId, @Param("bizDate") Date bizDate);
}
