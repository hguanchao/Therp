package com.th.erp.biz.retail.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.retail.entity.PosSaleLine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import lombok.Data;

@Mapper
public interface PosSaleLineMapper extends BaseMapper<PosSaleLine> {

    @Data
    class SaleLineQuery {
        private Long saleId;
        private Long originalSaleId;
        private Long productId;
        private Long batchId;
        private Long storeId;
        private Date startDate;
        private Date endDate;
        private List<Long> productIds;
    }

    @Data
    class ProductQty {
        private Long productId;
        private BigDecimal qty;
    }

    BigDecimal returnedQty(@Param("query") SaleLineQuery query);

    BigDecimal soldQty(@Param("saleId") Long saleId);

    BigDecimal returnedQtyByOriginal(@Param("originalSaleId") Long originalSaleId);

    BigDecimal returnedQtyByProductBatch(@Param("query") SaleLineQuery query);

    BigDecimal netSalesQty(@Param("query") SaleLineQuery query);

    List<ProductQty> netSalesQtyByProducts(@Param("query") SaleLineQuery query);

    List<PosSaleLine> listBySaleId(@Param("saleId") Long saleId);
}
