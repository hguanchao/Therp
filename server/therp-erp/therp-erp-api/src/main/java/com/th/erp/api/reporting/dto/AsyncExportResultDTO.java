package com.th.erp.api.reporting.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

/**
 * 异步导出提交结果
 */
@Data
@Schema(description = "异步导出结果")
public class AsyncExportResultDTO {

    @Schema(description = "任务id")
    private Long taskId;
    @Schema(description = "任务状态")
    private Integer status;
}
