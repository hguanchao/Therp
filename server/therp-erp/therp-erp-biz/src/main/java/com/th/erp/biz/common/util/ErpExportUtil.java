package com.th.erp.biz.common.util;

import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.PoiUtil;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * ERP 列表导出工具
 */
public final class ErpExportUtil {

    private ErpExportUtil() {
    }

    /**
     * 导出列表为 xlsx，空数据不生成文件
     *
     * @param fileName 下载文件名
     * @param rows     数据行
     * @param head     表头类型
     * @param response HTTP 响应
     * @param <T>      行类型
     * @throws IOException 写流失败
     */
    public static <T> void exports(String fileName, List<T> rows,
                                   Class<T> head, HttpServletResponse response) throws IOException {
        if (rows == null || rows.isEmpty()) {
            throw new ServiceException("没有可导出的数据");
        }
        PoiUtil.exports(fileName, rows, head, response);
    }
}
