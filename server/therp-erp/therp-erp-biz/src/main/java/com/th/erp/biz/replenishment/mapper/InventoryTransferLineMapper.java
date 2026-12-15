package com.th.erp.biz.replenishment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.erp.api.replenishment.entity.InventoryTransferLine;
import com.th.erp.api.replenishment.vo.InTransitVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import lombok.Data;

/**
 * 调拨明细数据访问
 */
@Mapper
public interface InventoryTransferLineMapper extends BaseMapper<InventoryTransferLine> {

    @Data
    class TransferLineQuery {
        private Long transferId;
        private Long storeId;
        private Long requestId;
        private Long productId;
        private List<Long> productIds;
    }

    @Data
    class ProductQty {
        private Long productId;
        private BigDecimal qty;
    }

    int deleteByTransferId(@Param("transferId") Long transferId);

    BigDecimal inTransitQty(@Param("query") TransferLineQuery query);

    List<ProductQty> inTransitByProducts(@Param("query") TransferLineQuery query);

    IPage<InTransitVO> pageInTransit(IPage<InTransitVO> page, @Param("query") TransferLineQuery query);

    List<InventoryTransferLine> listByTransferId(@Param("transferId") Long transferId);
}
