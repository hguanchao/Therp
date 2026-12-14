package com.th.erp.api.reporting.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 报表导出参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ReportExportDTO extends ReportQuery {

    @NotNull(message = "报表类型不能为空")
    private Integer reportType;
}
