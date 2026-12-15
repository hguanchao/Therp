package com.th.erp.biz.finance.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.finance.dto.FinAccountDTO;
import com.th.erp.api.finance.dto.query.FinAccountQuery;
import com.th.erp.api.finance.vo.FinAccountVO;
import com.th.erp.biz.finance.service.IFinAccountService;
import com.th.erp.biz.platform.service.DataScopeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/finance/accounts")
@Tag(name = "会计科目", description = "会计科目API接口控制器")
public class FinAccountController {

    private final IFinAccountService service;
    private final DataScopeService dataScopeService;

    @PostMapping("/pageList")
    @PreAuthorize("finance:account:pageList")
    @Operation(summary = "会计科目-分页列表")
    public R<IPage<FinAccountVO>> pageList(@RequestBody FinAccountQuery body) {
        return R.data(service.pageList(body));
    }

    @PostMapping("/list")
    @PreAuthorize("finance:account:pageList")
    @Operation(summary = "会计科目-公司全部科目")
    public R<List<FinAccountVO>> list(@RequestBody Long companyId) {
        return R.data(service.listByCompany(companyId));
    }

    @PostMapping("/save")
    @PreAuthorize("finance:account:save")
    @Operation(summary = "会计科目-保存")
    public R<FinAccountVO> save(@RequestBody @Valid FinAccountDTO body) {
        return R.data(service.save(body));
    }

    @PostMapping("/deleted")
    @PreAuthorize("finance:account:deleted")
    @Operation(summary = "会计科目-删除")
    public R<String> deleted(@RequestBody List<Long> ids) {
        return service.deleted(ids) ? R.success("删除成功") : R.fail("删除失败");
    }

    @PostMapping("/init")
    @PreAuthorize("finance:account:save")
    @Operation(summary = "会计科目-初始化默认科目与记账规则")
    public R<String> init(@RequestBody Long companyId) {
        dataScopeService.requireCompanyContext(companyId);
        service.initDefaults(companyId);
        return R.success("初始化成功");
    }
}
