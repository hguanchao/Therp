package com.th.erp.biz.retail.mapper;

import com.th.erp.api.retail.vo.PosProductVO;
import com.th.erp.api.retail.vo.PosStockVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import lombok.Data;

/**
 * POS 商品与库存只读查询
 */
@Mapper
public interface PosCatalogMapper {

    @Data
    class CatalogQuery {
        private Long storeId;
        private Long warehouseId;
        private Long productId;
        private List<Long> productIds;
        private String keyword;
        private String barcode;
    }

    List<PosProductVO> listProducts(@Param("query") CatalogQuery query);

    List<PosStockVO> listStock(@Param("query") CatalogQuery query);
}
