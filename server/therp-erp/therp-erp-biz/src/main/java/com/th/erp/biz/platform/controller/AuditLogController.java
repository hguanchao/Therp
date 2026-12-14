package com.th.erp.biz.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.platform.dto.query.AuditLogQuery;
import com.th.erp.api.platform.vo.AuditLogVO;
import com.th.erp.biz.platform.service.AuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ERP 审计日志查询接口
 */
@RestController
@AllArgsConstructor
@RequestMapping("/audit-logs")
@Tag(name = "审计日志", description = "ERP 关键业务操作日志查询API接口控制器")
public class AuditLogController {

    private final AuditLogService service;

    @PostMapping("/pageList")
    @PreAuthorize("platform:audit:pageList")
    @Operation(summary = "审计日志-分页列表")
    public R<IPage<AuditLogVO>> pageList(@RequestBody AuditLogQuery body) {
        return R.data(service.pageList(body));
    }
}
