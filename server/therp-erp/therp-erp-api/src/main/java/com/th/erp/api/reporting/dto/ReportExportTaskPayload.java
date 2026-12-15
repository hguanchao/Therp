package com.th.erp.api.reporting.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Set;

/**
 * 异步报表任务持久化载荷，数据范围只由服务端写入。
 */
@Data
public class ReportExportTaskPayload {

    @Schema(description = "查询条件")
    private ReportExportDTO query;
    @Schema(description = "可见公司id集合")
    private Set<Long> allowedCompanyIds;
    @Schema(description = "可见门店id集合")
    private Set<Long> allowedStoreIds;
}
