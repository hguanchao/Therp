package com.th.erp.biz.replenishment.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.replenishment.dto.query.InTransitQuery;
import com.th.erp.api.replenishment.dto.query.InventoryTransferQuery;
import com.th.erp.api.replenishment.vo.InTransitVO;
import com.th.erp.api.replenishment.vo.InventoryTransferVO;
import com.th.erp.biz.replenishment.service.IInventoryTransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 库存调拨接口
 */
@RestController
@AllArgsConstructor
@RequestMapping("/transfers")
@Tag(name = "库存调拨", description = "库存调拨查询API接口控制器")
public class InventoryTransferController {

    private final IInventoryTransferService service;

    @PostMapping("/pageList")
    @PreAuthorize("replenishment:transfer:pageList")
    @Operation(summary = "库存调拨-分页列表")
    public R<IPage<InventoryTransferVO>> pageList(@RequestBody InventoryTransferQuery body) {
        return R.data(service.pageList(body));
    }

    @PostMapping("/detail")
    @PreAuthorize("replenishment:transfer:detail")
    @Operation(summary = "库存调拨-详情")
    public R<InventoryTransferVO> detail(@RequestBody Long id) {
        return R.data(service.detail(id));
    }

    @PostMapping("/in-transit")
    @PreAuthorize("replenishment:transfer:inTransit")
    @Operation(summary = "库存调拨-在途数量查询")
    public R<IPage<InTransitVO>> inTransit(@RequestBody InTransitQuery body) {
        return R.data(service.pageInTransit(body));
    }
}
