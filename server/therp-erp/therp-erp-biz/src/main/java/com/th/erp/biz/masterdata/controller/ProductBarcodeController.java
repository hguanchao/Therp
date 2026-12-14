package com.th.erp.biz.masterdata.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.core.utils.ObjUtil;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.masterdata.dto.ProductBarcodeDTO;
import com.th.erp.api.masterdata.dto.query.ProductBarcodeQuery;
import com.th.erp.api.masterdata.vo.ProductBarcodeVO;
import com.th.erp.biz.masterdata.service.IProductBarcodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商品条码管理接口
 */
@RestController
@AllArgsConstructor
@RequestMapping("/product-barcodes")
@Tag(name = "商品条码管理", description = "商品条码管理API接口控制器")
public class ProductBarcodeController {

    private final IProductBarcodeService service;

    @PostMapping("/pageList")
    @PreAuthorize("masterdata:productBarcode:pageList")
    @Operation(summary = "商品条码管理-分页列表", description = "传入查询条件")
    public R<IPage<ProductBarcodeVO>> pageList(@RequestBody ProductBarcodeQuery body) {
        return R.data(service.pageList(body));
    }

    @PostMapping("/save")
    @PreAuthorize("masterdata:productBarcode:save")
    @Operation(summary = "商品条码管理-编辑信息", description = "传入表单数据")
    public R<String> save(@RequestBody @Valid ProductBarcodeDTO body) {
        boolean isSuccess = service.save(body);
        String msg = ObjUtil.isEmpty(body.getId()) ? "新增" : "修改";
        return isSuccess ? R.success(msg + "成功") : R.fail(msg + "失败");
    }

    @PostMapping("/deleted")
    @PreAuthorize("masterdata:productBarcode:deleted")
    @Operation(summary = "商品条码管理-删除信息", description = "传入商品条码id(支持批量)")
    public R<String> deleted(@RequestBody List<Long> ids) {
        boolean isSuccess = service.deleted(ids);
        return isSuccess ? R.success("删除成功") : R.fail("删除失败");
    }
}
