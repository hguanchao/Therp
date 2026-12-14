package com.th.erp.biz.finance.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.finance.dto.FinVoucherReverseDTO;
import com.th.erp.api.finance.dto.query.FinVoucherQuery;
import com.th.erp.api.finance.vo.FinVoucherVO;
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

@RestController
@AllArgsConstructor
@RequestMapping("/finance/vouchers")
@Tag(name = "会计凭证", description = "会计凭证API接口控制器")
public class FinVoucherController {

    private final IFinVoucherService service;

    @PostMapping("/pageList")
    @PreAuthorize("finance:voucher:pageList")
    @Operation(summary = "会计凭证-分页列表")
    public R<IPage<FinVoucherVO>> pageList(@RequestBody FinVoucherQuery body) {
        return R.data(service.pageList(body));
    }

    @PostMapping("/detail")
    @PreAuthorize("finance:voucher:detail")
    @Operation(summary = "会计凭证-详情")
    public R<FinVoucherVO> detail(@RequestBody Long id) {
        return R.data(service.detail(id));
    }

    @PostMapping("/{id}/post")
    @PreAuthorize("finance:voucher:post")
    @Operation(summary = "会计凭证-过账")
    public R<FinVoucherVO> post(@PathVariable Long id) {
        return R.data(service.post(id));
    }

    @PostMapping("/{id}/reverse")
    @PreAuthorize("finance:voucher:reverse")
    @Operation(summary = "会计凭证-红冲")
    public R<FinVoucherVO> reverse(@PathVariable Long id,
                                   @RequestBody @Valid FinVoucherReverseDTO body) {
        return R.data(service.reverse(id, body.getReason()));
    }
}
