package com.th.erp.biz.reporting.mapper;

import com.th.erp.api.reporting.dto.ReportQuery;
import com.th.erp.api.reporting.vo.DailySettlementReportVO;
import com.th.erp.api.reporting.vo.ProductSalesReportVO;
import com.th.erp.api.reporting.vo.ReplenishmentReportVO;
import com.th.erp.api.reporting.vo.StoreInventoryReportVO;
import com.th.erp.api.reporting.vo.StoreProfitReportVO;
import com.th.erp.api.reporting.vo.StoreSalesReportVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 门店报表只读查询
 */
@Mapper
public interface ReportMapper {

    List<StoreSalesReportVO> storeSales(@Param("query") ReportQuery query);

    List<ProductSalesReportVO> productSales(@Param("query") ReportQuery query);

    List<StoreInventoryReportVO> storeInventory(@Param("query") ReportQuery query);

    List<ReplenishmentReportVO> replenishment(@Param("query") ReportQuery query);

    List<DailySettlementReportVO> dailySettlement(@Param("query") ReportQuery query);

    List<StoreProfitReportVO> storeProfit(@Param("query") ReportQuery query);
}
