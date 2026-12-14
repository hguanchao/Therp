package com.th.erp.biz.reporting.controller;

import com.th.common.core.http.R;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.reporting.dto.AsyncExportResultDTO;
import com.th.erp.api.reporting.dto.ReportExportDTO;
import com.th.erp.api.reporting.dto.ReportQuery;
import com.th.erp.api.reporting.entity.RptExportTask;
import com.th.erp.api.reporting.vo.DailySettlementReportVO;
import com.th.erp.api.reporting.vo.ProductSalesReportVO;
import com.th.erp.api.reporting.vo.ReplenishmentReportVO;
import com.th.erp.api.reporting.vo.StoreInventoryReportVO;
import com.th.erp.api.reporting.vo.StoreProfitReportVO;
import com.th.erp.api.reporting.vo.StoreSalesReportVO;
import com.th.erp.biz.reporting.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import java.io.IOException;
import java.util.List;

/**
 * 门店报表接口
 */
@RestController
@AllArgsConstructor
@RequestMapping("/reports")
@Tag(name = "门店报表", description = "门店销售、商品、库存、补货、日结和毛利报表API接口控制器")
public class ReportController {

    private final ReportService service;

    @GetMapping("/store-sales")
    @PreAuthorize("report:store-sales")
    @Operation(summary = "报表-门店销售日报")
    public R<List<StoreSalesReportVO>> storeSales(@ModelAttribute ReportQuery query) {
        return R.data(service.storeSales(query));
    }

    @GetMapping("/product-sales")
    @PreAuthorize("report:product-sales")
    @Operation(summary = "报表-商品销售")
    public R<List<ProductSalesReportVO>> productSales(@ModelAttribute ReportQuery query) {
        return R.data(service.productSales(query));
    }

    @GetMapping("/store-inventory")
    @PreAuthorize("report:store-inventory")
    @Operation(summary = "报表-门店库存")
    public R<List<StoreInventoryReportVO>> storeInventory(@ModelAttribute ReportQuery query) {
        return R.data(service.storeInventory(query));
    }

    @GetMapping("/replenishment")
    @PreAuthorize("report:replenishment")
    @Operation(summary = "报表-补货执行")
    public R<List<ReplenishmentReportVO>> replenishment(@ModelAttribute ReportQuery query) {
        return R.data(service.replenishment(query));
    }

    @GetMapping("/daily-settlement")
    @PreAuthorize("report:daily-settlement")
    @Operation(summary = "报表-日结汇总")
    public R<List<DailySettlementReportVO>> dailySettlement(@ModelAttribute ReportQuery query) {
        return R.data(service.dailySettlement(query));
    }

    @GetMapping("/store-profit")
    @PreAuthorize("report:store-profit")
    @Operation(summary = "报表-门店毛利")
    public R<List<StoreProfitReportVO>> storeProfit(@ModelAttribute ReportQuery query) {
        return R.data(service.storeProfit(query));
    }

    @PostMapping("/export")
    @PreAuthorize("report:export")
    @Operation(summary = "报表-导出xlsx")
    public void export(@RequestBody @Valid ReportExportDTO body, HttpServletResponse response)
            throws IOException {
        service.export(body, response);
    }

    @PostMapping("/export/async")
    @PreAuthorize("report:export")
    @Operation(summary = "报表-提交异步导出")
    public R<AsyncExportResultDTO> submitExport(@RequestBody @Valid ReportExportDTO body) {
        return R.data(service.submitExport(body));
    }

    @GetMapping("/export/tasks/{taskId}")
    @PreAuthorize("report:export")
    @Operation(summary = "报表-异步导出任务状态")
    public R<RptExportTask> exportTask(@PathVariable Long taskId) {
        return R.data(service.exportTask(taskId));
    }

    @GetMapping("/export/tasks/{taskId}/download")
    @PreAuthorize("report:export")
    @Operation(summary = "报表-下载异步导出文件")
    public void download(@PathVariable Long taskId, HttpServletResponse response) throws IOException {
        service.download(taskId, response);
    }
}
