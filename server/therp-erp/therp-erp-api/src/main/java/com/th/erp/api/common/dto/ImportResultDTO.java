package com.th.erp.api.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 通用导入结果
 */
@Data
public class ImportResultDTO {

    private int total;
    private int success;
    private int failed;

    @Schema(description = "错误行：行号与原因")
    private List<Error> errors = new ArrayList<>();

    public void error(int row, String message) {
        failed++;
        errors.add(new Error(row, message));
    }

    public void success() {
        success++;
    }

    public record Error(int row, String message) {
    }
}
