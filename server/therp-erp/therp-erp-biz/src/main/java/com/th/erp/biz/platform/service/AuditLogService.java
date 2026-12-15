package com.th.erp.biz.platform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.JsonUtil;
import com.th.common.jdbc.provider.Page;
import com.th.common.web.utils.WebUtil;
import com.th.common.security.utils.AuthUtil;
import com.th.erp.api.platform.entity.AuditLog;
import com.th.erp.api.platform.dto.query.AuditLogQuery;
import com.th.erp.api.platform.vo.AuditLogVO;
import com.th.erp.biz.platform.mapper.AuditLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * ERP 审计日志写入
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogMapper auditLogMapper;
    private final DataScopeService dataScopeService;

    public IPage<AuditLogVO> pageList(AuditLogQuery query) {
        dataScopeService.applyCompanyScope(query);
        dataScopeService.applyStoreScope(query);
        LambdaQueryWrapper<AuditLog> wrapper = Wrappers.<AuditLog>lambdaQuery()
                .in(query.getAllowedCompanyIds() != null, AuditLog::getCompanyId, query.getAllowedCompanyIds())
                .in(query.getAllowedStoreIds() != null, AuditLog::getStoreId, query.getAllowedStoreIds())
                .eq(ObjUtil.isNotEmpty(query.getCompanyId()), AuditLog::getCompanyId, query.getCompanyId())
                .eq(ObjUtil.isNotEmpty(query.getStoreId()), AuditLog::getStoreId, query.getStoreId())
                .eq(ObjUtil.isNotEmpty(query.getUserId()), AuditLog::getUserId, query.getUserId())
                .eq(ObjUtil.isNotEmpty(query.getBizType()), AuditLog::getBizType, query.getBizType())
                .eq(ObjUtil.isNotEmpty(query.getBizId()), AuditLog::getBizId, query.getBizId())
                .eq(ObjUtil.isNotEmpty(query.getAction()), AuditLog::getAction, query.getAction())
                .ge(query.getStartTime() != null, AuditLog::getCreateTime, query.getStartTime())
                .le(query.getEndTime() != null, AuditLog::getCreateTime, query.getEndTime())
                .orderByDesc(AuditLog::getId);
        return auditLogMapper.selectPage(Page.create(query), wrapper)
                .convert(log -> BeanUtil.copy(log, AuditLogVO.class));
    }

    @Transactional(rollbackFor = Exception.class)
    public void record(Long companyId, Long storeId, Integer bizType, Long bizId,
                       Integer action, Object before, Object after) {
        try {
            AuditLog auditLog = new AuditLog();
            auditLog.setCompanyId(companyId);
            auditLog.setStoreId(storeId);
            auditLog.setUserId(AuthUtil.getUserId());
            auditLog.setBizType(bizType);
            auditLog.setBizId(bizId);
            auditLog.setAction(action);
            auditLog.setBeforeJson(toJson(before));
            auditLog.setAfterJson(toJson(after));
            HttpServletRequest request = currentRequest();
            if (request != null) {
                auditLog.setIp(WebUtil.getIp(request));
                auditLog.setUserAgent(request.getHeader("User-Agent"));
                auditLog.setRequestId(request.getHeader("X-Request-Id"));
            }
            auditLogMapper.insert(auditLog);
        } catch (Exception e) {
            log.error("Failed to write ERP audit log, bizType={}, bizId={}", bizType, bizId, e);
        }
    }

    private String toJson(Object value) {
        return value == null ? null : JsonUtil.toJson(value);
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

}
