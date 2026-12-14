package com.th.erp.biz.finance.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.finance.dto.FinPeriodDTO;
import com.th.erp.api.finance.dto.query.FinPeriodQuery;
import com.th.erp.api.finance.vo.FinPeriodVO;
import com.th.erp.biz.finance.service.IFinPeriodService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/finance/periods")
@Tag(name = "会计期间", description = "会计期间API接口控制器")
public class FinPeriodController {

    private final IFinPeriodService service;

    @PostMapping("/pageList")
    @PreAuthorize("finance:period:pageList")
    @Operation(summary = "会计期间-分页列表")
    public R<IPage<FinPeriodVO>> pageList(@RequestBody FinPeriodQuery body) {
        return R.data(service.pageList(body));
    }

    @PostMapping("/open")
    @PreAuthorize("finance:period:open")
    @Operation(summary = "会计期间-开启")
    public R<FinPeriodVO> open(@RequestBody @Valid FinPeriodDTO body) {
        return R.data(service.open(body.getCompanyId(), body.getPeriod()));
    }

    @PostMapping("/close")
    @PreAuthorize("finance:period:close")
    @Operation(summary = "会计期间-关账")
    public R<FinPeriodVO> close(@RequestBody @Valid FinPeriodDTO body) {
        return R.data(service.close(body.getCompanyId(), body.getPeriod()));
    }
}
