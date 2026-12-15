package com.th.erp.biz.procurement.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.cache.annotation.Idempotent;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.procurement.dto.PurchaseReceiptDTO;
import com.th.erp.api.procurement.dto.PurchaseReceiptReverseDTO;
import com.th.erp.api.procurement.dto.query.PurchaseReceiptQuery;
import com.th.erp.api.procurement.vo.PurchaseReceiptPostVO;
import com.th.erp.api.procurement.vo.PurchaseReceiptVO;
import com.th.erp.biz.procurement.service.IPurchaseReceiptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

/**
 * 采购收货接口
 */
@RestController
@AllArgsConstructor
@RequestMapping("/purchase-receipts")
@Tag(name = "采购收货", description = "采购收货API接口控制器")
public class PurchaseReceiptController {

    private final IPurchaseReceiptService service;

    @PostMapping("/pageList")
    @PreAuthorize("purchase:receipt:pageList")
    @Operation(summary = "采购收货-分页列表")
    public R<IPage<PurchaseReceiptVO>> pageList(@RequestBody PurchaseReceiptQuery body) {
        return R.data(service.pageList(body));
    }

    @PostMapping("/export")
    @PreAuthorize("purchase:receipt:pageList")
    @Operation(summary = "采购收货-导出xlsx")
    public void export(@RequestBody PurchaseReceiptQuery body, HttpServletResponse response) throws IOException {
        service.export(body, response);
    }

    @PostMapping("/detail")
    @PreAuthorize("purchase:receipt:detail")
    @Operation(summary = "采购收货-详情")
    public R<PurchaseReceiptVO> detail(@RequestBody Long id) {
        return R.data(service.detail(id));
    }

    @PostMapping("/save")
    @PreAuthorize("purchase:receipt:save")
    @Operation(summary = "采购收货-保存草稿")
    public R<PurchaseReceiptVO> save(@RequestBody @Valid PurchaseReceiptDTO body) {
        return R.data(service.save(body));
    }

    @PostMapping("/{id}/post")
    @PreAuthorize("purchase:receipt:post")
    @Idempotent(key = "#id", ttl = 300, message = "该采购收货单正在过账或已提交")
    @Operation(summary = "采购收货-入库过账")
    public R<PurchaseReceiptPostVO> post(@PathVariable Long id) {
        return R.data(service.post(id));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("purchase:receipt:cancel")
    @Operation(summary = "采购收货-取消草稿")
    public R<PurchaseReceiptVO> cancel(@PathVariable Long id) {
        return R.data(service.cancel(id));
    }

    @PostMapping("/{id}/reverse")
    @PreAuthorize("purchase:receipt:reverse")
    @Idempotent(key = "#id", ttl = 300, message = "该采购收货单正在红冲或已提交")
    @Operation(summary = "采购收货-已过账红冲")
    public R<PurchaseReceiptVO> reverse(@PathVariable Long id,
                                        @RequestBody @Valid PurchaseReceiptReverseDTO body) {
        return R.data(service.reverse(id, body));
    }
}
