package com.th.erp.api.reporting.dto;

import lombok.Data;

import java.util.Set;

/**
 * 异步报表任务持久化载荷，数据范围只由服务端写入。
 */
@Data
public class ReportExportTaskPayload {

    private ReportExportDTO query;
    private Set<Long> allowedCompanyIds;
    private Set<Long> allowedStoreIds;
}
