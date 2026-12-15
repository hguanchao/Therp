package com.th.erp.biz.replenishment.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.cache.annotation.Idempotent;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.replenishment.dto.ReplenishmentApproveDTO;
import com.th.erp.api.replenishment.dto.ReplenishmentRequestDTO;
import com.th.erp.api.replenishment.dto.ReplenishmentShipDTO;
import com.th.erp.api.replenishment.dto.query.ReplenishmentRequestQuery;
import com.th.erp.api.replenishment.vo.InventoryTransferVO;
import com.th.erp.api.replenishment.vo.ReplenishmentRequestVO;
import com.th.erp.biz.replenishment.service.IReplenishmentRequestService;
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
 * 门店补货申请接口
 */
@RestController
@AllArgsConstructor
@RequestMapping("/replenishments")
@Tag(name = "门店补货", description = "门店补货申请API接口控制器")
public class ReplenishmentRequestController {

    private final IReplenishmentRequestService service;

    @PostMapping("/pageList")
    @PreAuthorize("replenishment:request:pageList")
    @Operation(summary = "补货申请-分页列表")
    public R<IPage<ReplenishmentRequestVO>> pageList(@RequestBody ReplenishmentRequestQuery body) {
        return R.data(service.pageList(body));
    }

    @PostMapping("/detail")
    @PreAuthorize("replenishment:request:detail")
    @Operation(summary = "补货申请-详情")
    public R<ReplenishmentRequestVO> detail(@RequestBody Long id) {
        return R.data(service.detail(id));
    }

    @PostMapping("/save")
    @PreAuthorize("replenishment:request:save")
    @Operation(summary = "补货申请-保存草稿")
    public R<ReplenishmentRequestVO> save(@RequestBody @Valid ReplenishmentRequestDTO body) {
        return R.data(service.save(body));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("replenishment:request:submit")
    @Operation(summary = "补货申请-提交")
    public R<ReplenishmentRequestVO> submit(@PathVariable Long id) {
        return R.data(service.submit(id));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("replenishment:request:approve")
    @Idempotent(key = "#id + ':approve'", ttl = 300, message = "该补货申请正在审批或已提交")
    @Operation(summary = "补货申请-审批")
    public R<ReplenishmentRequestVO> approve(@PathVariable Long id,
                                             @RequestBody(required = false) ReplenishmentApproveDTO body) {
        return R.data(service.approve(id, body));
    }

    @PostMapping("/{id}/ship")
    @PreAuthorize("replenishment:request:ship")
    @Idempotent(key = "#id + ':ship'", ttl = 300, message = "该补货申请正在出库或已提交")
    @Operation(summary = "补货申请-分配并调拨出库")
    public R<InventoryTransferVO> ship(@PathVariable Long id,
                                       @RequestBody(required = false) ReplenishmentShipDTO body) {
        return R.data(service.ship(id, body));
    }
}
