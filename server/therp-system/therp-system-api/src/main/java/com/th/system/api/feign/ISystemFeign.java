package com.th.system.api.feign;

import com.th.common.core.constant.SysConst;
import com.th.common.security.model.AuthUser;
import com.th.system.api.entity.Config;
import com.th.system.api.entity.Dict;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 系统服务契约
 *
 * <p>只暴露服务间调用：网关会拦截 /internal 前缀，这类接口不对外。
 * 内部接口没有用户会话，租户一律通过查询条件显式传入。
 */
@FeignClient(name = SysConst.APPLICATION_SYSTEM_NAME, path = "/internal")
public interface ISystemFeign {

    /**
     * 配置和字典按 tenantId:code 缓存；写操作无法枚举全部旧键，统一按缓存名整体失效。
     */
    String CONFIG_CACHE = "sys:config";
    String DICT_CACHE = "sys:dict";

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
     * 读取租户级系统参数配置。
     *
     * @param tenantId 租户编码
     * @param code     参数键名
     * @return 配置实体，未配置时返回 null
     */
    @GetMapping(value = "/getConfig")
    Config getConfig(@RequestParam("tenantId") String tenantId, @RequestParam("code") String code);

    /**
     * 读取租户级字典中启用的字典项。
     *
     * @param tenantId 租户编码
     * @param code     字典分组编码
     * @return 启用的字典项列表
     */
    @GetMapping(value = "/dictList")
    List<Dict> dictList(@RequestParam("tenantId") String tenantId, @RequestParam("code") String code);
}
