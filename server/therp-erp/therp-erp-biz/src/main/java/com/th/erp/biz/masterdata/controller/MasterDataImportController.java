package com.th.erp.biz.masterdata.controller;

import com.alibaba.excel.EasyExcel;
import com.th.common.core.http.R;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.common.dto.ImportResultDTO;
import com.th.erp.api.masterdata.dto.ProductDTO;
import com.th.erp.api.masterdata.dto.StoreProductDTO;
import com.th.erp.api.masterdata.dto.SupplierDTO;
import com.th.erp.biz.common.service.ExcelImportService;
import com.th.erp.biz.masterdata.service.IProductService;
import com.th.erp.biz.masterdata.service.IStoreProductService;
import com.th.erp.biz.masterdata.service.ISupplierService;
import com.th.erp.api.inventory.dto.InitialStockDTO;
import com.th.erp.biz.inventory.service.InitialStockImportService;
import jakarta.servlet.http.HttpServletResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/masterdata/import")
@Tag(name = "主数据导入", description = "商品、供应商、门店商品和期初库存模板导入")
public class MasterDataImportController {

    private final ExcelImportService importService;
    private final IProductService productService;
    private final ISupplierService supplierService;
    private final IStoreProductService storeProductService;
    private final InitialStockImportService initialStockImportService;

    @PostMapping("/products")
    @PreAuthorize("masterdata:product:save")
    @Operation(summary = "商品模板导入")
    public R<ImportResultDTO> products(@RequestParam("file") MultipartFile file) {
        return R.data(importService.importRows(file, ProductDTO.class, productService::save));
    }

    @PostMapping("/suppliers")
    @PreAuthorize("masterdata:supplier:save")
    @Operation(summary = "供应商模板导入")
    public R<ImportResultDTO> suppliers(@RequestParam("file") MultipartFile file) {
        return R.data(importService.importRows(file, SupplierDTO.class, supplierService::save));
    }

    @PostMapping("/store-products")
    @PreAuthorize("masterdata:storeProduct:save")
    @Operation(summary = "门店商品模板导入")
    public R<ImportResultDTO> storeProducts(@RequestParam("file") MultipartFile file) {
        return R.data(importService.importRows(file, StoreProductDTO.class, storeProductService::save));
    }

    @PostMapping("/initial-stock")
    @PreAuthorize("masterdata:storeProduct:save")
    @Operation(summary = "期初库存模板导入")
    public R<ImportResultDTO> initialStock(@RequestParam("file") MultipartFile file) {
        return R.data(importService.importRows(file, InitialStockDTO.class, initialStockImportService::importStock));
    }

    @GetMapping("/templates/{type}")
    @Operation(summary = "下载主数据导入模板")
    public void template(@PathVariable("type") String type, HttpServletResponse response) throws IOException {
        Class<?> rowType = switch (type) {
            case "products" -> ProductDTO.class;
            case "suppliers" -> SupplierDTO.class;
            case "store-products" -> StoreProductDTO.class;
            case "initial-stock" -> InitialStockDTO.class;
            default -> throw new IllegalArgumentException("不支持的导入模板");
        };
        String filename = URLEncoder.encode(type + "-template.xlsx", StandardCharsets.UTF_8);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + filename);
        EasyExcel.write(response.getOutputStream(), rowType).sheet("导入模板").doWrite(List.of());
    }
}
