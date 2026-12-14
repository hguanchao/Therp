package com.th.erp.biz.retail.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.retail.entity.PosPayment;
import com.th.erp.biz.settlement.model.PaymentSum;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import lombok.Data;

@Mapper
public interface PosPaymentMapper extends BaseMapper<PosPayment> {

    @Data
    class PaymentQuery {
        private Long shiftId;
        private Long storeId;
        private Date bizDate;
    }

    BigDecimal sumCashByShift(@Param("shiftId") Long shiftId);

    List<PaymentSum> sumByStoreDate(@Param("query") PaymentQuery query);

    List<PosPayment> listBySaleId(@Param("saleId") Long saleId);
}
