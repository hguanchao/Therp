package com.th.erp.biz.reporting.service;

import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.DateUtil;
import com.th.common.core.utils.PoiUtil;
import com.th.common.security.utils.AuthUtil;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.reporting.dto.ReportExportDTO;
import com.th.erp.api.reporting.dto.ReportQuery;
import com.th.erp.api.reporting.entity.RptExportTask;
import com.th.erp.api.reporting.vo.DailySettlementReportVO;
import com.th.erp.api.reporting.vo.ProductSalesReportVO;
import com.th.erp.api.reporting.vo.ReplenishmentReportVO;
import com.th.erp.api.reporting.vo.StoreInventoryReportVO;
import com.th.erp.api.reporting.vo.StoreProfitReportVO;
import com.th.erp.api.reporting.vo.StoreSalesReportVO;
import com.th.erp.biz.reporting.mapper.ReportMapper;
import com.th.erp.biz.reporting.mapper.RptExportTaskMapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/**
 * 门店报表查询与导出
 */
@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportMapper reportMapper;
    private final RptExportTaskMapper exportTaskMapper;

    public List<StoreSalesReportVO> storeSales(ReportQuery query) {
        normalize(query);
        return reportMapper.storeSales(query);
    }

    public List<ProductSalesReportVO> productSales(ReportQuery query) {
        normalize(query);
        return reportMapper.productSales(query);
    }

    public List<StoreInventoryReportVO> storeInventory(ReportQuery query) {
        normalize(query);
        return reportMapper.storeInventory(query);
    }

    public List<ReplenishmentReportVO> replenishment(ReportQuery query) {
        normalize(query);
        return reportMapper.replenishment(query);
    }

    public List<DailySettlementReportVO> dailySettlement(ReportQuery query) {
        normalize(query);
        return reportMapper.dailySettlement(query);
    }

    public List<StoreProfitReportVO> storeProfit(ReportQuery query) {
        normalize(query);
        return reportMapper.storeProfit(query);
    }

    public void export(ReportExportDTO query, HttpServletResponse response) throws IOException {
        normalize(query);
        RptExportTask task = new RptExportTask();
        task.setCompanyId(query.getCompanyId());
        task.setUserId(AuthUtil.getUserId());
        task.setReportType(query.getReportType());
        task.setStatus(ErpStatus.ReportExportStatus.RUNNING);
        task.setStartedAt(new Date());
        exportTaskMapper.insert(task);
        try {
            int rowCount = switch (query.getReportType()) {
                case ErpStatus.ReportType.STORE_SALES -> {
                    List<StoreSalesReportVO> rows = reportMapper.storeSales(query);
                    PoiUtil.exports("门店销售日报", rows, StoreSalesReportVO.class, response);
                    yield rows.size();
                }
                case ErpStatus.ReportType.PRODUCT_SALES -> {
                    List<ProductSalesReportVO> rows = reportMapper.productSales(query);
                    PoiUtil.exports("商品销售报表", rows, ProductSalesReportVO.class, response);
                    yield rows.size();
                }
                case ErpStatus.ReportType.STORE_INVENTORY -> {
                    List<StoreInventoryReportVO> rows = reportMapper.storeInventory(query);
                    PoiUtil.exports("门店库存报表", rows, StoreInventoryReportVO.class, response);
                    yield rows.size();
                }
                case ErpStatus.ReportType.REPLENISHMENT -> {
                    List<ReplenishmentReportVO> rows = reportMapper.replenishment(query);
                    PoiUtil.exports("补货执行报表", rows, ReplenishmentReportVO.class, response);
                    yield rows.size();
                }
                case ErpStatus.ReportType.DAILY_SETTLEMENT -> {
                    List<DailySettlementReportVO> rows = reportMapper.dailySettlement(query);
                    PoiUtil.exports("日结汇总报表", rows, DailySettlementReportVO.class, response);
                    yield rows.size();
                }
                case ErpStatus.ReportType.STORE_PROFIT -> {
                    List<StoreProfitReportVO> rows = reportMapper.storeProfit(query);
                    PoiUtil.exports("门店毛利报表", rows, StoreProfitReportVO.class, response);
                    yield rows.size();
                }
                default -> throw new ServiceException("不支持的报表类型");
            };
            task.setStatus(ErpStatus.ReportExportStatus.SUCCESS);
            task.setRowCount(rowCount);
            task.setFileName("report-" + query.getReportType() + "-"
                    + DateUtil.format(new Date(), DateUtil.PURE_DATETIME_PATTERN) + ".xlsx");
            task.setFinishedAt(new Date());
            exportTaskMapper.updateById(task);
        } catch (Exception e) {
            task.setStatus(ErpStatus.ReportExportStatus.FAILED);
            task.setErrorMsg(e.getMessage() == null ? "导出失败" : e.getMessage());
            task.setFinishedAt(new Date());
            exportTaskMapper.updateById(task);
            if (e instanceof IOException ioException) {
                throw ioException;
            }
            if (e instanceof ServiceException serviceException) {
                throw serviceException;
            }
            throw new ServiceException("报表导出失败");
        }
    }

    private void normalize(ReportQuery query) {
        if (query.getCompanyId() == null) {
            throw new ServiceException("所属公司不能为空");
        }
        LocalDate end = query.getEndDate() == null ? LocalDate.now() : toLocalDate(query.getEndDate());
        LocalDate start = query.getStartDate() == null ? end.minusDays(29) : toLocalDate(query.getStartDate());
        if (start.isAfter(end)) {
            throw new ServiceException("开始日期不能晚于结束日期");
        }
        if (start.plusYears(1).isBefore(end)) {
            throw new ServiceException("报表查询跨度不能超过一年");
        }
        query.setStartDate(toDate(start));
        query.setEndDate(toDate(end));
    }

    private LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private Date toDate(LocalDate date) {
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
