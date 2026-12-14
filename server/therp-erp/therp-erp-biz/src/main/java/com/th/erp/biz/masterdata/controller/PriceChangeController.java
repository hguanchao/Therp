package com.th.erp.biz.masterdata.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.masterdata.dto.PriceChangeDTO;
import com.th.erp.api.masterdata.dto.query.PriceChangeQuery;
import com.th.erp.api.masterdata.vo.PriceChangeVO;
import com.th.erp.biz.masterdata.service.IPriceChangeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 门店商品调价接口
 */
@RestController
@AllArgsConstructor
@RequestMapping("/price-changes")
@Tag(name = "门店商品调价", description = "调价申请、提交和审批API接口控制器")
public class PriceChangeController {

    private final IPriceChangeService service;

    @PostMapping("/pageList")
    @PreAuthorize("masterdata:priceChange:pageList")
    @Operation(summary = "调价申请-分页列表")
    public R<IPage<PriceChangeVO>> pageList(@RequestBody PriceChangeQuery body) {
        return R.data(service.pageList(body));
    }

    @PostMapping("/detail")
    @PreAuthorize("masterdata:priceChange:detail")
    @Operation(summary = "调价申请-详情")
    public R<PriceChangeVO> detail(@RequestBody Long id) {
        return R.data(service.detail(id));
    }

    @PostMapping("/save")
    @PreAuthorize("masterdata:priceChange:save")
    @Operation(summary = "调价申请-保存草稿")
    public R<PriceChangeVO> save(@RequestBody @Valid PriceChangeDTO body) {
        return R.data(service.save(body));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("masterdata:priceChange:submit")
    @Operation(summary = "调价申请-提交")
    public R<PriceChangeVO> submit(@PathVariable Long id) {
        return R.data(service.submit(id));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("masterdata:priceChange:approve")
    @Operation(summary = "调价申请-审批通过")
    public R<PriceChangeVO> approve(@PathVariable Long id) {
        return R.data(service.approve(id));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("masterdata:priceChange:approve")
    @Operation(summary = "调价申请-审批驳回")
    public R<PriceChangeVO> reject(@PathVariable Long id) {
        return R.data(service.reject(id));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("masterdata:priceChange:cancel")
    @Operation(summary = "调价申请-取消")
    public R<PriceChangeVO> cancel(@PathVariable Long id) {
        return R.data(service.cancel(id));
    }
}
