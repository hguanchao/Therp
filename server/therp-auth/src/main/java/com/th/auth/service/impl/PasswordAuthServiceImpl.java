package com.th.auth.service.impl;

import com.th.auth.service.IAuthService;
import com.th.common.core.constant.IntConst;
import com.th.common.core.constant.SysConst;
import com.th.common.core.exception.AuthException;
import com.th.common.core.utils.CryptoUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.security.model.AuthInfo;
import com.th.common.security.model.AuthUser;
import com.th.common.security.utils.AuthUtil;
import com.th.common.web.utils.WebUtil;
import com.th.system.api.feign.ISystemFeign;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.platform.dto.AuditEventDTO;
import com.th.erp.api.platform.feign.IAuditFeign;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 密码认证
 */
@Service("password")
@RequiredArgsConstructor
public class PasswordAuthServiceImpl implements IAuthService {
    private final ISystemFeign systemFeign;
    private final IAuditFeign auditFeign;

    @Override
    public AuthInfo login(String tenantId, String account, String password) {
        if (StrUtil.isBlank(tenantId)) {
            tenantId = WebUtil.getRequest().getHeader(SysConst.TENANT_ID);
        }
        if (StrUtil.isBlank(tenantId)) {
            // 不做多租户，登录未显式传租户时使用默认租户
            tenantId = SysConst.DEFAULT_TENANT;
        }
        AuthUtil.checkLoginLock(tenantId, account);
        AuthUser authUser = systemFeign.userAuth(tenantId, account);
        if (authUser == null || !CryptoUtil.bcryptMatches(password, authUser.getPassword())) {
            AuthUtil.loginLock(tenantId, account);
            audit(tenantId, null, ErpStatus.AuditAction.LOGIN_FAIL, account);
            throw new AuthException("账号或密码错误");
        }
        if (IntConst.ZERO.equals(authUser.getStatus())) {
            throw new AuthException("当前用户已被禁用");
        }
        AuthUtil.loginUnlock(tenantId, account);
        AuthInfo info = AuthUtil.login(authUser);
        audit(tenantId, authUser.getId(), ErpStatus.AuditAction.LOGIN, authUser.getAccount());
        return info;
    }

    private void audit(String tenantId, Long userId, int action, String detail) {
        try {
            AuditEventDTO event = new AuditEventDTO();
            event.setTenantId(tenantId);
            event.setUserId(userId);
            event.setBizType(ErpStatus.AuditBizType.AUTH);
            event.setAction(action);
            event.setDetail(detail);
            auditFeign.record(event);
        } catch (Exception ignored) {
            // 审计服务异常不阻断登录
        }
    }
}
