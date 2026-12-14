package com.th.erp.biz.settlement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.settlement.entity.DailySettlement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import lombok.Data;

import java.util.Date;

@Mapper
public interface DailySettlementMapper extends BaseMapper<DailySettlement> {

    @Data
    class DailyQuery {
        private Long storeId;
        private Date bizDate;
    }

    DailySettlement selectForUpdate(@Param("id") Long id);

    DailySettlement findByStoreDate(@Param("query") DailyQuery query);
}
