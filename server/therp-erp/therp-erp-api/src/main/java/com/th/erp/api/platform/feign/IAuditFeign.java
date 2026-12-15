package com.th.erp.api.platform.feign;

import com.th.erp.api.platform.dto.AuditEventDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 审计写入接口，仅供认证和系统服务内部调用。
 */
@FeignClient(name = "therp-erp", path = "/internal/audit")
public interface IAuditFeign {

    @PostMapping("/record")
    void record(@RequestBody AuditEventDTO event);
}
