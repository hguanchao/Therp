package com.th.erp.api.reporting.dto;

import lombok.Data;

/**
 * 异步导出提交结果
 */
@Data
public class AsyncExportResultDTO {

    private Long taskId;
    private Integer status;
}
