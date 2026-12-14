package com.th.erp.biz.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.platform.entity.Sequence;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import lombok.Data;

/**
 * ERP 单据序列数据访问
 */
@Mapper
public interface SequenceMapper extends BaseMapper<Sequence> {

    @Data
    class SequenceQuery {
        private Long id;
        private Long companyId;
        private Integer seqType;
        private String period;
        private Integer batchSize;
    }

    Long nextValue(@Param("query") SequenceQuery query);
}
