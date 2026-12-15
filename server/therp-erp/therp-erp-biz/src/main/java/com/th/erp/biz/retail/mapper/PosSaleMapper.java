package com.th.erp.biz.retail.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.retail.entity.PosSale;
import com.th.erp.biz.settlement.model.SaleSummary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import lombok.Data;

@Mapper
public interface PosSaleMapper extends BaseMapper<PosSale> {

    @Data
    class SaleQuery {
        private Long id;
        private Long storeId;
        private String clientSaleId;
        private Date bizDate;
        private Long dailyId;
    }

    PosSale selectForUpdate(@Param("id") Long id);

    PosSale selectByClientSaleId(@Param("query") SaleQuery query);

    SaleSummary summary(@Param("query") SaleQuery query);

    long countUnsynced(@Param("query") SaleQuery query);

    long countSettledByOther(@Param("query") SaleQuery query);

    int bindDaily(@Param("query") SaleQuery query);

    int unbindDaily(@Param("dailyId") Long dailyId);

    int insertIgnoreDuplicate(@Param("sale") PosSale sale);
}
