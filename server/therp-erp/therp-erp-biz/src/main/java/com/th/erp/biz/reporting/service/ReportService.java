package com.th.erp.biz.reporting.service;

import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.DateUtil;
import com.th.common.core.utils.JsonUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.core.utils.PoiUtil;
import com.th.common.security.utils.AuthUtil;
import com.th.common.security.model.AuthUser;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.reporting.dto.AsyncExportResultDTO;
import com.th.erp.api.reporting.dto.ReportExportDTO;
import com.th.erp.api.reporting.dto.ReportExportTaskPayload;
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
import com.th.erp.biz.reporting.storage.ReportExportStorage;
import com.th.erp.biz.platform.service.DataScopeService;
import com.th.erp.biz.platform.service.ErpConfigService;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;

import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;

/**
 * 门店报表查询与导出
 */
@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportMapper reportMapper;
    private final RptExportTaskMapper exportTaskMapper;
    private final ReportExportStorage storage;
    private final ReportExportWorker exportWorker;
    private final DataScopeService dataScopeService;
    private final ErpConfigService configService;
    private final ThreadLocal<Integer> exportRowCount = new ThreadLocal<>();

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

    /**
     * 同步导出。
     *
     * <p>查询上限多取 1 行作为超限哨兵，可判断结果是否超过限制，无需额外执行总数统计查询。
     */
    public void export(ReportExportDTO query, HttpServletResponse response) throws IOException {
        normalize(query);
        int exportLimit = configService.integer("ERP_REPORT_EXPORT_MAX_ROWS", 10_000);
        query.setLimit(exportLimit > 0 ? exportLimit + 1 : null);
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
                    checkSyncLimit(rows.size());
                    PoiUtil.exports("门店销售日报", rows, StoreSalesReportVO.class, response);
                    yield rows.size();
                }
                case ErpStatus.ReportType.PRODUCT_SALES -> {
                    List<ProductSalesReportVO> rows = reportMapper.productSales(query);
                    checkSyncLimit(rows.size());
                    PoiUtil.exports("商品销售报表", rows, ProductSalesReportVO.class, response);
                    yield rows.size();
                }
                case ErpStatus.ReportType.STORE_INVENTORY -> {
                    List<StoreInventoryReportVO> rows = reportMapper.storeInventory(query);
                    checkSyncLimit(rows.size());
                    PoiUtil.exports("门店库存报表", rows, StoreInventoryReportVO.class, response);
                    yield rows.size();
                }
                case ErpStatus.ReportType.REPLENISHMENT -> {
                    List<ReplenishmentReportVO> rows = reportMapper.replenishment(query);
                    checkSyncLimit(rows.size());
                    PoiUtil.exports("补货执行报表", rows, ReplenishmentReportVO.class, response);
                    yield rows.size();
                }
                case ErpStatus.ReportType.DAILY_SETTLEMENT -> {
                    List<DailySettlementReportVO> rows = reportMapper.dailySettlement(query);
                    checkSyncLimit(rows.size());
                    PoiUtil.exports("日结汇总报表", rows, DailySettlementReportVO.class, response);
                    yield rows.size();
                }
                case ErpStatus.ReportType.STORE_PROFIT -> {
                    List<StoreProfitReportVO> rows = reportMapper.storeProfit(query);
                    checkSyncLimit(rows.size());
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

    /**
     * 异步导出。
     *
     * <p>同样使用“上限 + 1”哨兵控制单次加载量，写入每个报表页前再次校验，避免超大结果集进入内存。
     */
    public void exportAsync(Long taskId, ReportExportDTO query) {
        RptExportTask started = exportTaskMapper.selectById(taskId);
        if (started == null) {
            return;
        }
        String traceId = MDC.get("traceId");
        started.setStatus(ErpStatus.ReportExportStatus.RUNNING);
        started.setStartedAt(new Date());
        exportTaskMapper.updateById(started);
        try {
            if (StrUtil.isNotBlank(traceId)) {
                MDC.put("traceId", traceId);
            }
            normalize(query);
            int exportLimit = configService.integer("ERP_REPORT_ASYNC_EXPORT_MAX_ROWS", 100_000);
            query.setLimit(exportLimit > 0 ? exportLimit + 1 : null);
            String filePath = storage.save(taskId, output -> writeExcel(query, output));
            RptExportTask task = new RptExportTask();
            task.setId(taskId);
            task.setStatus(ErpStatus.ReportExportStatus.SUCCESS);
            task.setFilePath(filePath);
            task.setFileName("report-" + query.getReportType() + "-"
                    + DateUtil.format(new Date(), DateUtil.PURE_DATETIME_PATTERN) + ".xlsx");
            task.setRowCount(exportRowCount.get() == null ? 0 : exportRowCount.get());
            task.setFinishedAt(new Date());
            exportTaskMapper.updateById(task);
        } catch (Exception e) {
            RptExportTask task = new RptExportTask();
            task.setId(taskId);
            task.setStatus(ErpStatus.ReportExportStatus.FAILED);
            task.setErrorMsg(e.getMessage() == null ? "异步导出失败" : e.getMessage());
            task.setFinishedAt(new Date());
            exportTaskMapper.updateById(task);
        } finally {
            if (StrUtil.isBlank(traceId)) {
                MDC.remove("traceId");
            } else {
                MDC.put("traceId", traceId);
            }
            exportRowCount.remove();
        }
    }

    private void checkSyncLimit(int rows) {
        int limit = configService.integer("ERP_REPORT_EXPORT_MAX_ROWS", 10_000);
        if (limit > 0 && rows > limit) {
            throw new ServiceException("导出数据超过 " + limit + " 行，请使用异步导出");
        }
    }

    public AsyncExportResultDTO submitExport(ReportExportDTO query) {
        normalize(query);
        RptExportTask task = new RptExportTask();
        task.setCompanyId(query.getCompanyId());
        task.setUserId(AuthUtil.getUserId());
        task.setReportType(query.getReportType());
        ReportExportDTO persisted = new ReportExportDTO();
        persisted.setCompanyId(query.getCompanyId());
        persisted.setStoreId(query.getStoreId());
        persisted.setProductId(query.getProductId());
        persisted.setCategory(query.getCategory());
        persisted.setStartDate(query.getStartDate());
        persisted.setEndDate(query.getEndDate());
        persisted.setExpiryWarnOnly(query.getExpiryWarnOnly());
        persisted.setDiffOnly(query.getDiffOnly());
        persisted.setReportType(query.getReportType());
        ReportExportTaskPayload payload = new ReportExportTaskPayload();
        payload.setQuery(persisted);
        payload.setAllowedCompanyIds(query.getAllowedCompanyIds());
        payload.setAllowedStoreIds(query.getAllowedStoreIds());
        task.setQueryParams(JsonUtil.toJson(payload));
        task.setStatus(ErpStatus.ReportExportStatus.PENDING);
        exportTaskMapper.insert(task);
        AsyncExportResultDTO result = new AsyncExportResultDTO();
        result.setTaskId(task.getId());
        result.setStatus(task.getStatus());
        exportWorker.execute(task.getId(), query);
        return result;
    }

    @Scheduled(fixedDelay = 30000L)
    public void recoverExportTasks() {
        Set<Long> recovered = new HashSet<>();
        List<RptExportTask> pending = exportTaskMapper.selectList(
                Wrappers.<RptExportTask>lambdaQuery()
                        .in(RptExportTask::getStatus,
                                ErpStatus.ReportExportStatus.PENDING,
                                ErpStatus.ReportExportStatus.RUNNING)
                        .lt(RptExportTask::getCreateTime,
                                new Date(System.currentTimeMillis() - 60000L)));
        for (RptExportTask task : pending) {
            ReportExportTaskPayload payload = JsonUtil.parseObject(task.getQueryParams(), ReportExportTaskPayload.class);
            ReportExportDTO query = payload == null ? null : payload.getQuery();
            if (query == null) {
                task.setStatus(ErpStatus.ReportExportStatus.FAILED);
                task.setErrorMsg("导出参数或数据范围缺失");
                task.setFinishedAt(new Date());
                exportTaskMapper.updateById(task);
                continue;
            }
            query.setAllowedCompanyIds(payload.getAllowedCompanyIds());
            query.setAllowedStoreIds(payload.getAllowedStoreIds());
            if (!recovered.add(task.getId())) {
                continue;
            }
            exportWorker.execute(task.getId(), query);
        }
    }

    public RptExportTask exportTask(Long taskId) {
        RptExportTask task = exportTaskMapper.selectById(taskId);
        if (task == null || !ObjUtil.equals(task.getUserId(), AuthUtil.getUserId())) {
            throw new ServiceException("导出任务不存在");
        }
        return task;
    }

    public void download(Long taskId, HttpServletResponse response) throws IOException {
        RptExportTask task = exportTask(taskId);
        if (task.getStatus() != ErpStatus.ReportExportStatus.SUCCESS) {
            throw new ServiceException("导出任务尚未完成或已失败");
        }
        storage.download(task.getFilePath(), task.getFileName(), response);
    }

    private void writeExcel(ReportExportDTO query, OutputStream output) {
        ExcelWriter writer = EasyExcel.write(output).autoCloseStream(false).build();
        exportRowCount.set(writeSheet(writer, query, 0));
        writer.finish();
    }

    private int writeSheet(ExcelWriter writer, ReportExportDTO query, int sheetIndex) {
        return switch (query.getReportType()) {
            case ErpStatus.ReportType.STORE_SALES -> {
                List<StoreSalesReportVO> rows = reportMapper.storeSales(query);
                checkAsyncLimit(rows.size());
                write(writer, sheetIndex, "门店销售日报", StoreSalesReportVO.class, rows);
                yield rows.size();
            }
            case ErpStatus.ReportType.PRODUCT_SALES -> {
                List<ProductSalesReportVO> rows = reportMapper.productSales(query);
                checkAsyncLimit(rows.size());
                write(writer, sheetIndex, "商品销售报表", ProductSalesReportVO.class, rows);
                yield rows.size();
            }
            case ErpStatus.ReportType.STORE_INVENTORY -> {
                List<StoreInventoryReportVO> rows = reportMapper.storeInventory(query);
                checkAsyncLimit(rows.size());
                write(writer, sheetIndex, "门店库存报表", StoreInventoryReportVO.class, rows);
                yield rows.size();
            }
            case ErpStatus.ReportType.REPLENISHMENT -> {
                List<ReplenishmentReportVO> rows = reportMapper.replenishment(query);
                checkAsyncLimit(rows.size());
                write(writer, sheetIndex, "补货执行报表", ReplenishmentReportVO.class, rows);
                yield rows.size();
            }
            case ErpStatus.ReportType.DAILY_SETTLEMENT -> {
                List<DailySettlementReportVO> rows = reportMapper.dailySettlement(query);
                checkAsyncLimit(rows.size());
                write(writer, sheetIndex, "日结汇总报表", DailySettlementReportVO.class, rows);
                yield rows.size();
            }
            case ErpStatus.ReportType.STORE_PROFIT -> {
                List<StoreProfitReportVO> rows = reportMapper.storeProfit(query);
                checkAsyncLimit(rows.size());
                write(writer, sheetIndex, "门店毛利报表", StoreProfitReportVO.class, rows);
                yield rows.size();
            }
            default -> throw new ServiceException("不支持的报表类型");
        };
    }

    private <T> void write(ExcelWriter writer, int sheetIndex, String sheetName, Class<T> head, List<T> rows) {
        WriteSheet sheet = EasyExcel.writerSheet(sheetIndex, sheetName).head(head).build();
        writer.write(rows, sheet);
    }

    private void checkAsyncLimit(int rows) {
        int limit = configService.integer("ERP_REPORT_ASYNC_EXPORT_MAX_ROWS", 100_000);
        if (limit > 0 && rows > limit) {
            throw new ServiceException("异步导出数据超过 " + limit + " 行上限");
        }
    }

    private void normalize(ReportQuery query) {
        if (query.getCompanyId() == null) {
            throw new ServiceException("所属公司不能为空");
        }
        AuthUser user = AuthUtil.getUser();
        if (user == null) {
            if (query.getAllowedCompanyIds() == null || query.getAllowedCompanyIds().isEmpty()) {
                throw new ServiceException("报表数据范围缺失，请重新提交导出");
            }
        } else {
            dataScopeService.requireCompanyContext(query.getCompanyId());
            if (query.getStoreId() != null) {
                dataScopeService.requireStore(query.getStoreId());
            }
            query.setAllowedCompanyIds(Set.of(query.getCompanyId()));
            if (dataScopeService.isUnrestricted(user)) {
                query.setAllowedStoreIds(Set.of());
            } else {
                Set<Long> storeIds = dataScopeService.accessibleStoreIds(user);
                query.setAllowedStoreIds(storeIds.isEmpty() ? Set.of(-1L) : storeIds);
            }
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
