package com.th.erp.biz.reporting.storage;

import com.th.common.core.exception.ServiceException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/**
 * 报表导出文件本地存储
 */
@Component
public class ReportExportStorage {

    @Value("${therp.report.export-dir:${java.io.tmpdir}/therp-reports}")
    private String exportDir;

    public String save(Long taskId, Consumer<OutputStream> writer) {
        Path directory = Path.of(exportDir);
        Path file = directory.resolve("report-" + taskId + ".xlsx");
        try {
            Files.createDirectories(directory);
            try (var output = Files.newOutputStream(file)) {
                writer.accept(output);
            }
            return file.toAbsolutePath().toString();
        } catch (IOException e) {
            throw new ServiceException("报表文件写入失败");
        }
    }

    public void download(String filePath, String fileName, HttpServletResponse response) throws IOException {
        Path file = Path.of(filePath);
        if (!Files.exists(file) || !file.toAbsolutePath().startsWith(Path.of(exportDir).toAbsolutePath())) {
            throw new ServiceException("报表文件不存在或已过期");
        }
        String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                .replace("+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename*=UTF-8''" + encoded);
        try (InputStream input = Files.newInputStream(file)) {
            input.transferTo(response.getOutputStream());
        }
    }
}
