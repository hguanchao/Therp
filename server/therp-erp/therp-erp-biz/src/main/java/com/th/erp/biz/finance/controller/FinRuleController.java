package com.th.erp.biz.finance.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.finance.dto.FinRuleDTO;
import com.th.erp.api.finance.dto.query.FinRuleQuery;
import com.th.erp.api.finance.vo.FinRuleVO;
import com.th.erp.biz.finance.service.IFinRuleService;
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
@RequestMapping("/finance/rules")
@Tag(name = "记账规则", description = "记账规则API接口控制器")
public class FinRuleController {

    private final IFinRuleService service;

    @PostMapping("/pageList")
    @PreAuthorize("finance:rule:pageList")
    @Operation(summary = "记账规则-分页列表")
    public R<IPage<FinRuleVO>> pageList(@RequestBody FinRuleQuery body) {
        return R.data(service.pageList(body));
    }

    @PostMapping("/save")
    @PreAuthorize("finance:rule:save")
    @Operation(summary = "记账规则-保存")
    public R<FinRuleVO> save(@RequestBody @Valid FinRuleDTO body) {
        return R.data(service.save(body));
    }

    @PostMapping("/deleted")
    @PreAuthorize("finance:rule:deleted")
    @Operation(summary = "记账规则-删除")
    public R<String> deleted(@RequestBody List<Long> ids) {
        return service.deleted(ids) ? R.success("删除成功") : R.fail("删除失败");
    }
}
