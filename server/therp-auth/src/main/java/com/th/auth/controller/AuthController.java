package com.th.auth.controller;

import com.th.auth.model.dto.LoginDTO;
import com.th.auth.service.IAuthService;
import com.th.auth.service.ICaptchaAuthService;
import com.th.common.cache.annotation.RateLimit;
import com.th.common.core.exception.AuthException;
import com.th.common.core.http.R;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.SpringUtil;
import com.th.common.security.model.AuthInfo;
import com.th.common.security.model.AuthUser;
import com.th.common.security.utils.AuthUtil;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.platform.dto.AuditEventDTO;
import com.th.erp.api.platform.feign.IAuditFeign;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@Tag(name = "认证服务", description = "认证服务API接口控制器")
public class AuthController {
    private final ICaptchaAuthService captchaAuthService;
    private final IAuditFeign auditFeign;

    @PostMapping("/login")
    @RateLimit(permits = 30, interval = 60)
    @Operation(summary = "认证服务-登录", description = "传入账号和密码")
    public R<AuthInfo> login(@Valid @RequestBody LoginDTO body) {
        IAuthService authService = SpringUtil.getBean(body.getGrantType());
        if (authService == null) {
            throw new AuthException("登录失败，授权类型不正确");
        }
        return R.data(authService.login(body.getTenantId(), body.getAccount(), body.getPassword()));
    }

    @PostMapping("/refresh")
    @Operation(summary = "认证服务-刷新JWT令牌")
    public R<AuthInfo> refresh(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new AuthException("刷新令牌不能为空");
        }
        return R.data(AuthUtil.refresh(refreshToken));
    }

    @PostMapping("/logout")
    @Operation(summary = "认证服务-退出登录")
    public R<String> logout(HttpServletRequest request) {
        AuthUser user = AuthUtil.getUser();
        AuthUtil.logout(request);
        if (user != null) {
            try {
                AuditEventDTO event = new AuditEventDTO();
                event.setTenantId(user.getTenantId());
                event.setUserId(user.getId());
                event.setBizType(ErpStatus.AuditBizType.AUTH);
                event.setAction(ErpStatus.AuditAction.LOGOUT);
                event.setDetail(user.getAccount());
                auditFeign.record(event);
            } catch (Exception ignored) {
                // 审计服务异常不阻断退出
            }
        }
        return R.success("退出成功");
    }

    @GetMapping("/{type}/captcha")
    @RateLimit(permits = 30, interval = 60)
    @Operation(summary = "认证服务-获取验证码")
    public R<Map<String, String>> captcha(@PathVariable("type") Integer type, HttpServletRequest request) {
        if (ObjUtil.equals(1, type)) {
            // 图形验证码
            return R.data(captchaAuthService.graphicsCaptcha(request));
        } else {
            // 手机验证码
            return R.data(captchaAuthService.sendPhoneCaptcha(request));
        }
    }
}
