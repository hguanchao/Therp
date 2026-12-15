package com.th.erp.biz.platform.service;

import com.th.common.core.utils.StrUtil;
import com.th.common.security.model.AuthUser;
import com.th.common.security.utils.AuthUtil;
import com.th.system.api.feign.ISystemFeign;
import com.th.system.api.entity.Config;
import com.th.system.api.entity.Dict;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * ERP 业务参数读取。参数统一维护在系统管理的 sys_config 中。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ErpConfigService {

    private final ISystemFeign systemFeign;

    public String value(String code, String defaultValue) {
        AuthUser user = AuthUtil.getUser();
        if (user == null || StrUtil.isBlank(user.getTenantId())) {
            return defaultValue;
        }
        try {
            Config config = systemFeign.getConfig(user.getTenantId(), code);
            return config == null || StrUtil.isBlank(config.getValue()) ? defaultValue : config.getValue();
        } catch (Exception e) {
            log.warn("读取系统参数失败，使用默认值：{}", code, e);
            return defaultValue;
        }
    }

    public BigDecimal decimal(String code, BigDecimal defaultValue) {
        try {
            return new BigDecimal(value(code, defaultValue.toPlainString()));
        } catch (NumberFormatException e) {
            log.warn("系统参数不是有效数字：{}", code);
            return defaultValue;
        }
    }

    public int integer(String code, int defaultValue) {
        try {
            return Integer.parseInt(value(code, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            log.warn("系统参数不是有效整数：{}", code);
            return defaultValue;
        }
    }

    public boolean bool(String code, boolean defaultValue) {
        String value = value(code, String.valueOf(defaultValue));
        return "true".equalsIgnoreCase(value) || "1".equals(value) || "是".equals(value);
    }

    public boolean dictValueEnabled(String code, String value) {
        AuthUser user = AuthUtil.getUser();
        if (user == null || StrUtil.isBlank(user.getTenantId())) {
            return true;
        }
        try {
            List<Dict> dicts = systemFeign.dictList(user.getTenantId(), code);
            return dicts.isEmpty() || dicts.stream().anyMatch(dict -> value.equals(dict.getValue()));
        } catch (Exception e) {
            log.warn("读取系统字典失败，跳过字典校验：{}", code, e);
            return true;
        }
    }
}
