package com.th.erp.biz.replenishment.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.cache.annotation.Idempotent;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.replenishment.dto.StoreReceiptDTO;
import com.th.erp.api.replenishment.dto.StoreReceiptDiffApproveDTO;
import com.th.erp.api.replenishment.dto.query.StoreReceiptQuery;
import com.th.erp.api.replenishment.vo.StoreReceiptVO;
import com.th.erp.biz.replenishment.service.IStoreReceiptService;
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
 * 门店收货接口
 */
@RestController
@AllArgsConstructor
@RequestMapping("/store-receipts")
@Tag(name = "门店收货", description = "门店收货API接口控制器")
public class StoreReceiptController {

    private final IStoreReceiptService service;

    @PostMapping("/pageList")
    @PreAuthorize("replenishment:receipt:pageList")
    @Operation(summary = "门店收货-分页列表")
    public R<IPage<StoreReceiptVO>> pageList(@RequestBody StoreReceiptQuery body) {
        return R.data(service.pageList(body));
    }

    @PostMapping("/export")
    @PreAuthorize("replenishment:receipt:pageList")
    @Operation(summary = "门店收货-导出xlsx")
    public void export(@RequestBody StoreReceiptQuery body, HttpServletResponse response) throws IOException {
        service.export(body, response);
    }

    @PostMapping("/detail")
    @PreAuthorize("replenishment:receipt:detail")
    @Operation(summary = "门店收货-详情")
    public R<StoreReceiptVO> detail(@RequestBody Long id) {
        return R.data(service.detail(id));
    }

    @PostMapping("/save")
    @PreAuthorize("replenishment:receipt:save")
    @Operation(summary = "门店收货-保存草稿")
    public R<StoreReceiptVO> save(@RequestBody @Valid StoreReceiptDTO body) {
        return R.data(service.save(body));
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("replenishment:receipt:confirm")
    @Idempotent(key = "#id", ttl = 300, message = "该门店收货单正在确认或已提交")
    @Operation(summary = "门店收货-确认收货")
    public R<StoreReceiptVO> confirm(@PathVariable Long id) {
        return R.data(service.confirm(id));
    }

    @PostMapping("/{id}/diff/approve")
    @PreAuthorize("replenishment:receipt:approve")
    @Operation(summary = "门店收货-差异审批")
    public R<StoreReceiptVO> approveDiff(@PathVariable Long id,
                                        @RequestBody @Valid StoreReceiptDiffApproveDTO body) {
        return R.data(service.approveDiff(id, body));
    }
}
