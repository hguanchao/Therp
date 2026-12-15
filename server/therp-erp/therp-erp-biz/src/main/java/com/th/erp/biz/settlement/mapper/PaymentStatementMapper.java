package com.th.erp.biz.settlement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.settlement.entity.PaymentStatement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Mapper
public interface PaymentStatementMapper extends BaseMapper<PaymentStatement> {

    @Data
    class StatementQuery {
        private Long storeId;
        private Date bizDate;
        private Integer method;
        private String transactionNo;
    }

    long countByMethodTransactionNo(@Param("query") StatementQuery query);

    List<PaymentStatement> listByStoreDate(@Param("query") StatementQuery query);

    int insertIfAbsent(@Param("statement") PaymentStatement statement);
}
