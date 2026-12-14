package com.th.erp.biz.procurement.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.procurement.dto.PurchaseOrderDTO;
import com.th.erp.api.procurement.dto.query.PurchaseOrderQuery;
import com.th.erp.api.procurement.vo.PurchaseOrderVO;
import com.th.erp.biz.procurement.service.IPurchaseOrderService;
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
 * 采购订单接口
 */
@RestController
@AllArgsConstructor
@RequestMapping("/purchase-orders")
@Tag(name = "采购订单", description = "采购订单API接口控制器")
public class PurchaseOrderController {

    private final IPurchaseOrderService service;

    @PostMapping("/pageList")
    @PreAuthorize("purchase:order:pageList")
    @Operation(summary = "采购订单-分页列表")
    public R<IPage<PurchaseOrderVO>> pageList(@RequestBody PurchaseOrderQuery body) {
        return R.data(service.pageList(body));
    }

    @PostMapping("/export")
    @PreAuthorize("purchase:order:pageList")
    @Operation(summary = "采购订单-导出xlsx")
    public void export(@RequestBody PurchaseOrderQuery body, HttpServletResponse response) throws IOException {
        service.export(body, response);
    }

    @PostMapping("/detail")
    @PreAuthorize("purchase:order:detail")
    @Operation(summary = "采购订单-详情")
    public R<PurchaseOrderVO> detail(@RequestBody Long id) {
        return R.data(service.detail(id));
    }

    @PostMapping("/save")
    @PreAuthorize("purchase:order:save")
    @Operation(summary = "采购订单-保存草稿")
    public R<PurchaseOrderVO> save(@RequestBody @Valid PurchaseOrderDTO body) {
        return R.data(service.save(body));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("purchase:order:submit")
    @Operation(summary = "采购订单-提交")
    public R<PurchaseOrderVO> submit(@PathVariable Long id) {
        return R.data(service.submit(id));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("purchase:order:approve")
    @Operation(summary = "采购订单-审批")
    public R<PurchaseOrderVO> approve(@PathVariable Long id) {
        return R.data(service.approve(id));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("purchase:order:cancel")
    @Operation(summary = "采购订单-作废")
    public R<PurchaseOrderVO> cancel(@PathVariable Long id) {
        return R.data(service.cancel(id));
    }
}
