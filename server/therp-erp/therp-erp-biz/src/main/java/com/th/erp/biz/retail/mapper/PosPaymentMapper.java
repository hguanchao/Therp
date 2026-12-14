package com.th.erp.biz.retail.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.retail.entity.PosPayment;
import com.th.erp.biz.settlement.model.PaymentSum;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Mapper
public interface PosPaymentMapper extends BaseMapper<PosPayment> {

    @Select("""
            SELECT COALESCE(SUM(p.amount), 0)
              FROM pos_payment p
              JOIN pos_sale s ON s.id = p.sale_id
             WHERE s.shift_id = #{shiftId}
               AND s.status IN (1, 2, 3)
               AND s.is_deleted = 0
               AND p.status = 1
               AND p.payment_method = 1
               AND p.is_deleted = 0
            """)
    BigDecimal sumCashByShift(@Param("shiftId") Long shiftId);

    @Select("""
            SELECT p.payment_method AS method, COALESCE(SUM(p.amount), 0) AS amount
              FROM pos_payment p
              JOIN pos_sale s ON s.id = p.sale_id
             WHERE s.store_id = #{storeId}
               AND s.biz_date = #{bizDate}
               AND s.status IN (1, 2, 3)
               AND s.sync_status = 2
               AND s.is_deleted = 0
               AND p.status = 1
               AND p.is_deleted = 0
             GROUP BY p.payment_method
            """)
    List<PaymentSum> sumByStoreDate(@Param("storeId") Long storeId,
                                    @Param("bizDate") Date bizDate);
}
