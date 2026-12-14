package com.th.erp.biz.retail.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.retail.entity.PosShift;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import lombok.Data;

@Mapper
public interface PosShiftMapper extends BaseMapper<PosShift> {

    @Data
    class ShiftQuery {
        private Long id;
        private Long storeId;
        private Long userId;
        private Date bizDate;
    }

    PosShift selectForUpdate(@Param("id") Long id);

    PosShift selectOpen(@Param("query") ShiftQuery query);

    long countOpenByStore(@Param("storeId") Long storeId);

    int markSettled(@Param("query") ShiftQuery query);

    int markClosed(@Param("query") ShiftQuery query);
}
