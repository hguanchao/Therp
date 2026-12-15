package com.th.erp.api.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 通用导入结果
 */
@Data
@Schema(description = "通用导入结果")
public class ImportResultDTO {

    @Schema(description = "总行数")
    private int total;
    @Schema(description = "成功数")
    private int success;
    @Schema(description = "失败数")
    private int failed;

    @Schema(description = "错误列表")
    private List<Error> errors = new ArrayList<>();

    public void error(int row, String message) {
        failed++;
        errors.add(new Error(row, message));
    }

    public void success() {
        success++;
    }

    @Schema(description = "导入错误行")
    public record Error(
            @Schema(description = "Excel行号") int row,
            @Schema(description = "错误原因") String message
    ) {
    }
}
