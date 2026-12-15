package com.th.erp.biz.common.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.th.common.core.exception.ServiceException;
import com.th.erp.api.common.dto.ImportResultDTO;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Excel 模板导入：统一收集行号与错误原因。
 */
@Service
@RequiredArgsConstructor
public class ExcelImportService {

    private final Validator validator;

    public <T> ImportResultDTO importRows(MultipartFile file, Class<T> type,
                                          Function<T, ?> saver) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException("导入文件不能为空");
        }
        ImportResultDTO result = new ImportResultDTO();
        try (var inputStream = file.getInputStream()) {
            EasyExcel.read(inputStream, type, new ReadListener<T>() {
            @Override
            public void invoke(T data, AnalysisContext context) {
                int row = context.readRowHolder().getRowIndex() + 1;
                result.setTotal(result.getTotal() + 1);
                try {
                    validate(data);
                    saver.apply(data);
                    result.success();
                } catch (Exception e) {
                    result.error(row, e.getMessage() == null ? "导入失败" : e.getMessage());
                }
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
            }
            }).sheet().doRead();
        } catch (Exception e) {
            throw new ServiceException("Excel 导入失败：" + e.getMessage());
        }
        return result;
    }

    private <T> void validate(T data) {
        var violations = validator.validate(data);
        if (violations.isEmpty()) {
            return;
        }
        String message = violations.stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("；"));
        throw new ServiceException(message);
    }
}
