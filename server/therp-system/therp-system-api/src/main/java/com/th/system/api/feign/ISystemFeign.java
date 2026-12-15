package com.th.system.api.feign;

import com.th.common.core.constant.SysConst;
import com.th.common.security.model.AuthUser;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 系统服务契约
 *
 * <p>只暴露服务间调用：网关会拦截 /internal 前缀，这类接口不对外。
 * 内部接口没有用户会话，租户一律通过查询条件显式传入。
 */
@FeignClient(name = SysConst.APPLICATION_SYSTEM_NAME, path = "/internal")
public interface ISystemFeign {

    /**
     * 获取认证用户信息
     *
     * @param tenantId 租户id
     * @param account  用户账号
     * @return 认证用户信息
     */
    @GetMapping(value = "/user/auth")
    AuthUser userAuth(@RequestParam("tenantId") String tenantId, @RequestParam("account") String account);

    /**
     * 读取租户级系统参数。
     *
     * @param tenantId 租户编码
     * @param code     参数键名
     * @return 参数值，未配置时返回 null
     */
    @GetMapping(value = "/config/value")
    String configValue(@RequestParam("tenantId") String tenantId, @RequestParam("code") String code);

    /**
     * 读取租户级字典中启用的字典项值。
     *
     * @param tenantId 租户编码
     * @param code     字典分组编码
     * @return 启用字典项的值列表
     */
    @GetMapping(value = "/dict/values")
    java.util.List<String> dictValues(@RequestParam("tenantId") String tenantId, @RequestParam("code") String code);
}
