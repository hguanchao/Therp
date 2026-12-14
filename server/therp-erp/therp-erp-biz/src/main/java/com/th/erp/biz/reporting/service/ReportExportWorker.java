package com.th.erp.biz.reporting.service;

import com.th.erp.api.reporting.dto.ReportExportDTO;
import com.th.erp.biz.reporting.mapper.RptExportTaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 异步导出执行入口；独立 Bean 确保 @Async 代理生效。
 */
@Component
@RequiredArgsConstructor
public class ReportExportWorker {

    private final ReportService reportService;
    private final RptExportTaskMapper exportTaskMapper;

    @Async("reportExportExecutor")
    public void execute(Long taskId, ReportExportDTO query) {
        reportService.exportAsync(taskId, query);
    }
}
