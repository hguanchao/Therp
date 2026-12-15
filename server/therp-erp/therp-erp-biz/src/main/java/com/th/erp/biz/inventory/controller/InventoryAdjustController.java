package com.th.erp.biz.inventory.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.inventory.dto.InventoryAdjustDTO;
import com.th.erp.api.inventory.dto.query.InventoryAdjustQuery;
import com.th.erp.api.inventory.vo.InventoryAdjustVO;
import com.th.erp.api.inventory.vo.InventoryStockVO;
import com.th.erp.biz.inventory.service.IInventoryAdjustService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 库存调整接口
 */
@RestController
@AllArgsConstructor
@RequestMapping("/inventory/adjustments")
@Tag(name = "库存调整", description = "库存调整API接口控制器")
public class InventoryAdjustController {

    private final IInventoryAdjustService service;

    @PostMapping("/pageList")
    @PreAuthorize("inventory:adjust:pageList")
    @Operation(summary = "库存调整-分页列表")
    public R<IPage<InventoryAdjustVO>> pageList(@RequestBody InventoryAdjustQuery body) {
        return R.data(service.pageList(body));
    }

    @PostMapping("/detail")
    @PreAuthorize("inventory:adjust:detail")
    @Operation(summary = "库存调整-详情")
    public R<InventoryAdjustVO> detail(@RequestBody Long id) {
        return R.data(service.detail(id));
    }

    @PostMapping("/save")
    @PreAuthorize("inventory:adjust:save")
    @Operation(summary = "库存调整-保存草稿")
    public R<InventoryAdjustVO> save(@RequestBody @Valid InventoryAdjustDTO body) {
        return R.data(service.save(body));
    }

    @PostMapping("/{id}/post")
    @PreAuthorize("inventory:adjust:post")
    @Operation(summary = "库存调整-过账")
    public R<InventoryAdjustVO> post(@PathVariable Long id) {
        return R.data(service.post(id));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("inventory:adjust:cancel")
    @Operation(summary = "库存调整-取消")
    public R<InventoryAdjustVO> cancel(@PathVariable Long id) {
        return R.data(service.cancel(id));
    }

    @GetMapping("/stock")
    @PreAuthorize({"inventory:adjust:pageList", "replenishment:request:ship"})
    @Operation(summary = "库存调整-仓库库存批次查询")
    public R<List<InventoryStockVO>> stock(@RequestParam("warehouseId") Long warehouseId,
                                           @RequestParam(value = "productId", required = false) Long productId,
                                           @RequestParam(value = "productIds", required = false) List<Long> productIds) {
        List<Long> ids = new java.util.ArrayList<>();
        if (productId != null) {
            ids.add(productId);
        }
        if (productIds != null) {
            ids.addAll(productIds);
        }
        return R.data(service.stock(warehouseId, ids));
    }
}
