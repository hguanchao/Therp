package com.th.system.biz.feign;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.plugins.InterceptorIgnoreHelper;
import com.baomidou.mybatisplus.core.plugins.IgnoreStrategy;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.NumUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.core.utils.TreeUtil;
import com.th.common.security.model.AuthPerm;
import com.th.common.security.model.AuthUser;
import com.th.system.api.entity.Role;
import com.th.system.api.entity.RoleDept;
import com.th.system.api.entity.User;
import com.th.system.api.entity.Config;
import com.th.system.api.entity.Dict;
import com.th.system.api.enums.DataScopeEnum;
import com.th.system.api.feign.ISystemFeign;
import com.th.system.api.vo.tree.MenuTree;
import com.th.system.biz.service.IDeptService;
import com.th.system.biz.service.IConfigService;
import com.th.system.biz.service.IRoleDeptService;
import com.th.system.biz.service.IUserRoleService;
import com.th.system.biz.service.IUserService;
import com.th.system.biz.service.IDictService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 系统服务契约的服务端实现
 *
 * <p>内部接口没有用户会话：租户由查询条件显式限定，并跳过租户拦截器，
 * 否则会被拼上 tenant_id = '' 查不到数据。
 */
@RestController
@RequestMapping("/internal")
@RequiredArgsConstructor
public class SystemFeign implements ISystemFeign {

    private final IUserService userService;
    private final IDeptService deptService;
    private final IUserRoleService userRoleService;
    private final IRoleDeptService roleDeptService;
    private final IConfigService configService;
    private final IDictService dictService;

    @Override
    public AuthUser userAuth(String tenantId, String account) {
        User user = userService.auth(tenantId, account);
        if (user == null) {
            return null;
        }
        AuthUser authUser = BeanUtil.copy(user, AuthUser.class);
        List<Role> userRoles = userRoleService.userRoles(CollUtil.asList(user.getId()));
        authUser.setRoleId(userRoles.stream().map(item -> StrUtil.toStr(item.getId())).collect(Collectors.joining(",")));
        List<MenuTree> permissions = userService.permissions(user.getTenantId(), user.getId(), user.getIsSuper());
        // 权限查询返回平铺列表，登录后需组树下发，前端依赖 children 渲染多级菜单
        authUser.setPermissions(TreeUtil.build(BeanUtil.copy(permissions, AuthPerm.class)));
        fillDataScope(authUser, CollUtil.toLongList(user.getDeptId()), userRoles);
        return authUser;
    }

    /**
     * 按显式租户读取配置并缓存。
     *
     * <p>内部 Feign 请求没有用户会话，先关闭自动租户条件，避免与传入的 tenantId 条件重复或冲突。
     */
    @Override
    @Cacheable(cacheNames = ISystemFeign.CONFIG_CACHE,
            key = "#root.args[0] + ':' + #root.args[1]", unless = "#result == null")
    public Config getConfig(String tenantId, String code) {
        return InterceptorIgnoreHelper.execute(
                IgnoreStrategy.builder().tenantLine(true).build(),
                () -> configService.getOne(Wrappers.<Config>lambdaQuery()
                        .eq(Config::getTenantId, tenantId).eq(Config::getCode, code).last("LIMIT 1"))
        );
    }

    /**
     * 按显式租户读取启用字典项并缓存。
     *
     * <p>与配置查询相同，自动租户拦截器在这里不可用，租户过滤只由方法参数显式提供。
     */
    @Override
    @Cacheable(cacheNames = ISystemFeign.DICT_CACHE, key = "#root.args[0] + ':' + #root.args[1]")
    public List<Dict> dictList(String tenantId, String code) {
        return InterceptorIgnoreHelper.execute(
                IgnoreStrategy.builder().tenantLine(true).build(),
                () -> dictService.list(Wrappers.<Dict>lambdaQuery()
                        .eq(Dict::getTenantId, tenantId).eq(Dict::getCode, code)
                        .gt(Dict::getParentId, 0L).eq(Dict::getStatus, 1).isNotNull(Dict::getValue))
        );
    }

    /**
     * 计算数据可见范围
     *
     * <p>登录时算一次随会话缓存，SQL 拦截器直接读快照，不在每次查询时回表。
     * 多角色取并集，任一角色可看全部即为全部。
     *
     * @param authUser    认证用户
     * @param userDeptIds 用户所属组织节点id集合
     * @param roles       用户角色列表
     */
    private void fillDataScope(AuthUser authUser, List<Long> userDeptIds, List<Role> roles) {
        Set<Long> contextDeptIds = userDeptIds.stream()
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toSet());
        authUser.setContextDeptIds(contextDeptIds);
        Set<Long> deptIds = new HashSet<>();
        Set<Long> customDeptIds = new HashSet<>();
        boolean self = false;
        for (Role role : roles) {
            DataScopeEnum scope = DataScopeEnum.of(role.getDataScope());
            if (scope == null) {
                continue;
            }
            switch (scope) {
                // 可看全部时其余角色不必再算，直接定稿返回
                case ALL -> {
                    authUser.setDataAll(true);
                    authUser.setDataSelf(false);
                    authUser.setDataDeptIds(Set.of());
                    return;
                }
                case CUSTOM -> customDeptIds.addAll(roleDeptService.listObjs(Wrappers.<RoleDept>lambdaQuery()
                        .select(RoleDept::getDeptId).eq(RoleDept::getRoleId, role.getId())));
                case DEPT -> deptIds.addAll(contextDeptIds);
                case DEPT_AND_CHILD -> {
                    if (!contextDeptIds.isEmpty()) {
                        deptIds.addAll(deptService.selfAndChildIds(List.copyOf(contextDeptIds)));
                    }
                }
                case SELF -> self = true;
            }
        }
        if (!customDeptIds.isEmpty()) {
            deptIds.addAll(deptService.selfAndChildIds(List.copyOf(customDeptIds)));
        }
        authUser.setDataAll(false);
        authUser.setDataSelf(self);
        authUser.setDataDeptIds(deptIds);
    }
}
