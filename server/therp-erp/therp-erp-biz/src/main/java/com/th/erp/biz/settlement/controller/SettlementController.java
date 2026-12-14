package com.th.erp.biz.settlement.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.cache.annotation.Idempotent;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.settlement.dto.SettlementCreateDTO;
import com.th.erp.api.settlement.dto.SettlementDiffApproveDTO;
import com.th.erp.api.settlement.dto.SettlementReconcileDTO;
import com.th.erp.api.settlement.dto.SettlementReopenDTO;
import com.th.erp.api.settlement.dto.query.SettlementQuery;
import com.th.erp.api.settlement.vo.DailySettlementVO;
import com.th.erp.api.settlement.vo.PaymentStatementImportVO;
import com.th.erp.api.settlement.vo.PaymentStatementVO;
import com.th.erp.biz.settlement.service.IDailySettlementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 日结对账接口
 */
@RestController
@AllArgsConstructor
@RequestMapping("/settlements")
@Tag(name = "日结对账", description = "日结、对账、差异审批和反结账API接口控制器")
public class SettlementController {

    private final IDailySettlementService service;

    @PostMapping
    @PreAuthorize("settlement:create")
    @Idempotent(key = "#body.storeId + ':' + #body.bizDate", ttl = 300, message = "该日结正在处理或已创建")
    @Operation(summary = "日结-创建或获取")
    public R<DailySettlementVO> create(@RequestBody @Valid SettlementCreateDTO body) {
        return R.data(service.createOrGet(body));
    }

    @PostMapping("/{id}/reconcile")
    @PreAuthorize("settlement:reconcile")
    @Operation(summary = "日结-录入实际收款并计算差异")
    public R<DailySettlementVO> reconcile(@PathVariable Long id,
                                          @RequestBody @Valid SettlementReconcileDTO body) {
        return R.data(service.reconcile(id, body));
    }

    @PostMapping("/{id}/diff/approve")
    @PreAuthorize("settlement:approve")
    @Operation(summary = "日结-差异审批")
    public R<DailySettlementVO> approveDiff(@PathVariable Long id,
                                            @RequestBody @Valid SettlementDiffApproveDTO body) {
        return R.data(service.approveDiff(id, body));
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("settlement:confirm")
    @Idempotent(key = "#id", ttl = 300, message = "该日结正在确认中")
    @Operation(summary = "日结-确认并生成凭证")
    public R<DailySettlementVO> confirm(@PathVariable Long id) {
        return R.data(service.confirm(id));
    }

    @PostMapping("/{id}/reopen")
    @PreAuthorize("settlement:reopen")
    @Operation(summary = "日结-反结账")
    public R<DailySettlementVO> reopen(@PathVariable Long id,
                                       @RequestBody @Valid SettlementReopenDTO body) {
        return R.data(service.reopen(id, body));
    }

    @PostMapping("/pageList")
    @PreAuthorize("settlement:pageList")
    @Operation(summary = "日结-分页列表")
    public R<IPage<DailySettlementVO>> pageList(@RequestBody SettlementQuery body) {
        return R.data(service.pageList(body));
    }

    @PostMapping("/detail")
    @PreAuthorize("settlement:detail")
    @Operation(summary = "日结-详情")
    public R<DailySettlementVO> detail(@RequestBody Long id) {
        return R.data(service.detail(id));
    }

    @PostMapping("/{id}/statements/import")
    @PreAuthorize("settlement:statement:import")
    @Idempotent(key = "#id", ttl = 300, message = "该日结对账单正在导入中")
    @Operation(summary = "日结-导入支付对账流水CSV")
    public R<PaymentStatementImportVO> importStatements(@PathVariable Long id,
                                                        @RequestPart("file") MultipartFile file) {
        return R.data(service.importStatements(id, file));
    }

    @PostMapping("/{id}/statements")
    @PreAuthorize("settlement:statement:list")
    @Operation(summary = "日结-支付对账流水")
    public R<List<PaymentStatementVO>> statements(@PathVariable Long id) {
        return R.data(service.listStatements(id));
    }
}
