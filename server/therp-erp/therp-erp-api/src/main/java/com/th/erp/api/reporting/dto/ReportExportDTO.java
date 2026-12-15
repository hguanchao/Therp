package com.th.erp.api.reporting.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 报表导出参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "报表导出")
public class ReportExportDTO extends ReportQuery {

    @NotNull(message = "报表类型不能为空")
    @Schema(description = "报表类型")
    private Integer reportType;
}
