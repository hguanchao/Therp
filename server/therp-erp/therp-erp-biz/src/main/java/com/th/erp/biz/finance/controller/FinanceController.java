package com.th.erp.biz.finance.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.finance.dto.FinAccountDTO;
import com.th.erp.api.finance.dto.FinPeriodDTO;
import com.th.erp.api.finance.dto.FinRuleDTO;
import com.th.erp.api.finance.dto.FinVoucherReverseDTO;
import com.th.erp.api.finance.dto.query.FinAccountQuery;
import com.th.erp.api.finance.dto.query.FinPeriodQuery;
import com.th.erp.api.finance.dto.query.FinRuleQuery;
import com.th.erp.api.finance.dto.query.FinVoucherQuery;
import com.th.erp.api.finance.vo.FinAccountVO;
import com.th.erp.api.finance.vo.FinPeriodVO;
import com.th.erp.api.finance.vo.FinRuleVO;
import com.th.erp.api.finance.vo.FinVoucherVO;
import com.th.erp.biz.finance.service.IFinAccountService;
import com.th.erp.biz.finance.service.IFinPeriodService;
import com.th.erp.biz.finance.service.IFinRuleService;
import com.th.erp.biz.finance.service.IFinVoucherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 财务凭证接口
 */
@RestController
@AllArgsConstructor
@RequestMapping("/finance")
@Tag(name = "财务凭证", description = "科目、记账规则、期间和凭证API接口控制器")
public class FinanceController {

    private final IFinAccountService accountService;
    private final IFinRuleService ruleService;
    private final IFinPeriodService periodService;
    private final IFinVoucherService voucherService;

    @PostMapping("/accounts/pageList")
    @PreAuthorize("finance:account:pageList")
    @Operation(summary = "会计科目-分页列表")
    public R<IPage<FinAccountVO>> accountPageList(@RequestBody FinAccountQuery body) {
        return R.data(accountService.pageList(body));
    }

    @PostMapping("/accounts/list")
    @PreAuthorize("finance:account:pageList")
    @Operation(summary = "会计科目-公司全部科目")
    public R<List<FinAccountVO>> accountList(@RequestBody Long companyId) {
        return R.data(accountService.listByCompany(companyId));
    }

    @PostMapping("/accounts/save")
    @PreAuthorize("finance:account:save")
    @Operation(summary = "会计科目-保存")
    public R<FinAccountVO> accountSave(@RequestBody @Valid FinAccountDTO body) {
        return R.data(accountService.save(body));
    }

    @PostMapping("/accounts/deleted")
    @PreAuthorize("finance:account:deleted")
    @Operation(summary = "会计科目-删除")
    public R<String> accountDeleted(@RequestBody List<Long> ids) {
        return accountService.deleted(ids) ? R.success("删除成功") : R.fail("删除失败");
    }

    @PostMapping("/accounts/init")
    @PreAuthorize("finance:account:save")
    @Operation(summary = "会计科目-初始化默认科目与记账规则")
    public R<String> accountInit(@RequestBody Long companyId) {
        accountService.initDefaults(companyId);
        return R.success("初始化成功");
    }

    @PostMapping("/rules/pageList")
    @PreAuthorize("finance:rule:pageList")
    @Operation(summary = "记账规则-分页列表")
    public R<IPage<FinRuleVO>> rulePageList(@RequestBody FinRuleQuery body) {
        return R.data(ruleService.pageList(body));
    }

    @PostMapping("/rules/save")
    @PreAuthorize("finance:rule:save")
    @Operation(summary = "记账规则-保存")
    public R<FinRuleVO> ruleSave(@RequestBody @Valid FinRuleDTO body) {
        return R.data(ruleService.save(body));
    }

    @PostMapping("/rules/deleted")
    @PreAuthorize("finance:rule:deleted")
    @Operation(summary = "记账规则-删除")
    public R<String> ruleDeleted(@RequestBody List<Long> ids) {
        return ruleService.deleted(ids) ? R.success("删除成功") : R.fail("删除失败");
    }

    @PostMapping("/periods/pageList")
    @PreAuthorize("finance:period:pageList")
    @Operation(summary = "会计期间-分页列表")
    public R<IPage<FinPeriodVO>> periodPageList(@RequestBody FinPeriodQuery body) {
        return R.data(periodService.pageList(body));
    }

    @PostMapping("/periods/open")
    @PreAuthorize("finance:period:open")
    @Operation(summary = "会计期间-开启")
    public R<FinPeriodVO> periodOpen(@RequestBody @Valid FinPeriodDTO body) {
        return R.data(periodService.open(body.getCompanyId(), body.getPeriod()));
    }

    @PostMapping("/periods/close")
    @PreAuthorize("finance:period:close")
    @Operation(summary = "会计期间-关账")
    public R<FinPeriodVO> periodClose(@RequestBody @Valid FinPeriodDTO body) {
        return R.data(periodService.close(body.getCompanyId(), body.getPeriod()));
    }

    @PostMapping("/vouchers/pageList")
    @PreAuthorize("finance:voucher:pageList")
    @Operation(summary = "会计凭证-分页列表")
    public R<IPage<FinVoucherVO>> voucherPageList(@RequestBody FinVoucherQuery body) {
        return R.data(voucherService.pageList(body));
    }

    @PostMapping("/vouchers/detail")
    @PreAuthorize("finance:voucher:detail")
    @Operation(summary = "会计凭证-详情")
    public R<FinVoucherVO> voucherDetail(@RequestBody Long id) {
        return R.data(voucherService.detail(id));
    }

    @PostMapping("/vouchers/{id}/post")
    @PreAuthorize("finance:voucher:post")
    @Operation(summary = "会计凭证-过账")
    public R<FinVoucherVO> voucherPost(@PathVariable Long id) {
        return R.data(voucherService.post(id));
    }

    @PostMapping("/vouchers/{id}/reverse")
    @PreAuthorize("finance:voucher:reverse")
    @Operation(summary = "会计凭证-红冲")
    public R<FinVoucherVO> voucherReverse(@PathVariable Long id,
                                          @RequestBody @Valid FinVoucherReverseDTO body) {
        return R.data(voucherService.reverse(id, body.getReason()));
    }
}
