package com.th.erp.biz.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.platform.entity.Sequence;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * ERP 单据序列数据访问
 */
@Mapper
public interface SequenceMapper extends BaseMapper<Sequence> {

    /**
     * PostgreSQL 原子取号
     */
    @Select("""
            INSERT INTO ep_sequence (id, company_id, seq_type, period, current_value, create_time)
            VALUES (#{id}, #{companyId}, #{seqType}, #{period}, 1, now())
            ON CONFLICT (company_id, seq_type, period)
            DO UPDATE SET current_value = ep_sequence.current_value + 1, update_time = now()
            RETURNING current_value
            """)
    Long nextValue(@Param("id") Long id,
                   @Param("companyId") Long companyId,
                   @Param("seqType") Integer seqType,
                   @Param("period") String period);
}
