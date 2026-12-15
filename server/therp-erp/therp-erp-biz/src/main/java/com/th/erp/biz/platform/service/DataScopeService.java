package com.th.erp.biz.platform.service;

import com.th.common.core.constant.IntConst;
import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.security.model.AuthUser;
import com.th.common.security.utils.AuthUtil;
import com.th.common.jdbc.provider.Query;
import com.th.erp.api.masterdata.entity.Company;
import com.th.erp.api.masterdata.entity.Store;
import com.th.erp.biz.masterdata.mapper.CompanyMapper;
import com.th.erp.biz.masterdata.mapper.StoreMapper;
import com.th.erp.api.platform.vo.OrgDeptVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;

/**
 * 数据范围：复用登录态中的组织节点（sys_dept）授权。
 *
 * <p>公司、门店在 sys_dept 中按父子节点维护；dataDeptIds 已由系统模块在登录时展开到子节点。
 */
@Service
@RequiredArgsConstructor
public class DataScopeService {

    private final StoreMapper storeMapper;
    private final CompanyMapper companyMapper;
    private final IOrgDeptService orgDeptService;

    public boolean isUnrestricted(AuthUser user) {
        return user != null
                && (IntConst.ONE.equals(user.getIsSuper()) || Boolean.TRUE.equals(user.getDataAll()));
    }

    public Set<Long> deptIds(AuthUser user) {
        return user == null || CollUtil.isEmpty(user.getDataDeptIds())
                ? Collections.emptySet() : user.getDataDeptIds();
    }

    public Set<Long> accessibleCompanyIds() {
        return accessibleCompanyIds(AuthUtil.getUser());
    }

    public Set<Long> accessibleStoreIds() {
        return accessibleStoreIds(AuthUtil.getUser());
    }

    public Set<Long> contextStoreIds() {
        return contextStoreIds(AuthUtil.getUser());
    }

    public Set<Long> contextCompanyIds() {
        return contextCompanyIds(AuthUtil.getUser());
    }

    public Set<Long> accessibleStoreIds(AuthUser user) {
        if (isUnrestricted(user)) {
            return Collections.emptySet();
        }
        return resolveStoreIds(expandByAncestors(deptIds(user)));
    }

    public Set<Long> accessibleCompanyIds(AuthUser user) {
        if (isUnrestricted(user)) {
            return Collections.emptySet();
        }
        return resolveCompanyIds(expandByAncestors(deptIds(user)));
    }

    /**
     * 将组织节点批量映射为可访问门店。
     *
     * <p>门店 ID 可直接对应组织节点 ID，同时补充按组织编码关联的门店；先批量查询再合并，
     * 避免按每个组织节点循环执行存在性查询。
     */
    private Set<Long> resolveStoreIds(Set<Long> deptIds) {
        if (deptIds.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> deptCodes = orgDeptService.listByIds(deptIds).stream()
                .map(OrgDeptVO::getCode)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        Set<Long> result = storeMapper.selectList(Wrappers.<Store>lambdaQuery()
                        .select(Store::getId)
                        .in(Store::getId, deptIds)
                        .eq(Store::getIsDeleted, 0))
                .stream()
                .map(Store::getId)
                .collect(Collectors.toSet());
        if (!deptCodes.isEmpty()) {
            storeMapper.selectList(Wrappers.<Store>lambdaQuery()
                            .select(Store::getId)
                            .in(Store::getCode, deptCodes)
                            .eq(Store::getIsDeleted, 0))
                    .stream()
                    .map(Store::getId)
                    .filter(Objects::nonNull)
                    .forEach(result::add);
        }
        return result;
    }

    /**
     * 将组织节点批量映射为可访问公司。
     *
     * <p>公司既可直接关联组织节点 ID，也可通过组织编码关联，两种关系一次合并为权限集合。
     */
    private Set<Long> resolveCompanyIds(Set<Long> deptIds) {
        if (deptIds.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> deptCodes = orgDeptService.listByIds(deptIds).stream()
                .map(OrgDeptVO::getCode)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        Set<Long> result = companyMapper.selectList(Wrappers.<Company>lambdaQuery()
                        .select(Company::getId)
                        .in(Company::getId, deptIds)
                        .eq(Company::getIsDeleted, 0))
                .stream()
                .map(Company::getId)
                .collect(Collectors.toSet());
        if (!deptCodes.isEmpty()) {
            companyMapper.selectList(Wrappers.<Company>lambdaQuery()
                            .select(Company::getId)
                            .in(Company::getCode, deptCodes)
                            .eq(Company::getIsDeleted, 0))
                    .stream()
                    .map(Company::getId)
                    .filter(Objects::nonNull)
                    .forEach(result::add);
        }
        return result;
    }

    public Set<Long> accessibleCompanyContextIds(AuthUser user) {
        Set<Long> companyIds = new HashSet<>(accessibleCompanyIds(user));
        Set<Long> storeIds = accessibleStoreIds(user);
        if (!storeIds.isEmpty()) {
            storeMapper.selectList(Wrappers.<Store>lambdaQuery()
                            .select(Store::getCompanyId)
                            .in(Store::getId, storeIds)
                            .eq(Store::getIsDeleted, 0))
                    .stream()
                    .map(Store::getCompanyId)
                    .filter(ObjUtil::isNotEmpty)
                    .forEach(companyIds::add);
        }
        return companyIds;
    }

    public Set<Long> accessibleCompanyContextIds() {
        return accessibleCompanyContextIds(AuthUtil.getUser());
    }

    public void applyCompanyScope(Query query) {
        AuthUser user = AuthUtil.getUser();
        if (isUnrestricted(user)) {
            return;
        }
        Set<Long> companyIds = accessibleCompanyIds(user);
        query.setAllowedCompanyIds(companyIds.isEmpty() ? Set.of(-1L) : companyIds);
        applySelfScope(query, user);
    }

    public void applyStoreScope(Query query) {
        AuthUser user = AuthUtil.getUser();
        if (isUnrestricted(user)) {
            return;
        }
        Set<Long> storeIds = accessibleStoreIds(user);
        query.setAllowedStoreIds(storeIds.isEmpty() ? Set.of(-1L) : storeIds);
        applySelfScope(query, user);
    }

    private void applySelfScope(Query query, AuthUser user) {
        if (user != null && Boolean.TRUE.equals(user.getDataSelf()) && user.getId() != null) {
            query.setSelfUserId(user.getId());
        }
    }

    public void requireCompany(Long companyId) {
        if (companyId == null) {
            throw new ServiceException("所属公司不能为空");
        }
        AuthUser user = AuthUtil.getUser();
        if (isUnrestricted(user)) {
            return;
        }
        if (deptIds(user).isEmpty() && contextDeptIds(user).isEmpty()) {
            throw new ServiceException("当前账号未配置组织数据范围");
        }
        if (!accessibleCompanyIds(user).contains(companyId)
                && !contextCompanyIds(user).contains(companyId)) {
            throw new ServiceException("无权访问该公司数据");
        }
    }

    public void requireCompanyContext(Long companyId) {
        if (companyId == null) {
            throw new ServiceException("所属公司不能为空");
        }
        AuthUser user = AuthUtil.getUser();
        if (isUnrestricted(user)) {
            return;
        }
        if (deptIds(user).isEmpty() && contextDeptIds(user).isEmpty()) {
            throw new ServiceException("当前账号未配置组织数据范围");
        }
        if (!accessibleCompanyContextIds(user).contains(companyId)
                && !contextCompanyIds(user).contains(companyId)) {
            throw new ServiceException("无权访问该公司数据");
        }
    }

    public void requireStore(Long storeId) {
        if (storeId == null) {
            throw new ServiceException("门店不能为空");
        }
        AuthUser user = AuthUtil.getUser();
        if (isUnrestricted(user)) {
            return;
        }
        if (deptIds(user).isEmpty() && contextDeptIds(user).isEmpty()) {
            throw new ServiceException("当前账号未配置组织数据范围");
        }
        if (allowsStore(user, storeId, null)) {
            return;
        }
        Store store = storeMapper.selectById(storeId);
        if (store == null || store.getIsDeleted() != null && store.getIsDeleted() == 1) {
            throw new ServiceException("门店不存在");
        }
        throw new ServiceException("无权访问该门店数据");
    }

    public boolean allowsCompany(AuthUser user, Long companyId) {
        if (isUnrestricted(user)) {
            return true;
        }
        if (companyId == null) {
            return false;
        }
        return accessibleCompanyIds(user).contains(companyId)
                || contextCompanyIds(user).contains(companyId);
    }

    public boolean allowsStore(AuthUser user, Long storeId, Long companyId) {
        if (isUnrestricted(user)) {
            return true;
        }
        Set<Long> deptIds = expandByAncestors(deptIds(user));
        if (deptIds(user).isEmpty() && contextDeptIds(user).isEmpty()) {
            return false;
        }
        if (storeId != null && contextStoreIds(user).contains(storeId)) {
            return true;
        }
        Set<String> deptCodes = orgDeptService.listByIds(deptIds).stream()
                .map(OrgDeptVO::getCode)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        if (storeId != null) {
            if (deptIds.contains(storeId)) {
                return true;
            }
            Store store = storeMapper.selectById(storeId);
            if (store == null || store.getIsDeleted() != null && store.getIsDeleted() == 1) {
                return false;
            }
            if (deptCodes.contains(store.getCode()) || accessibleCompanyIds(user).contains(store.getCompanyId())) {
                return true;
            }
        }
        return companyId != null && allowsCompany(user, companyId);
    }

    private Set<Long> contextDeptIds(AuthUser user) {
        return user == null || CollUtil.isEmpty(user.getContextDeptIds())
                ? Collections.emptySet() : user.getContextDeptIds();
    }

    private Set<Long> contextStoreIds(AuthUser user) {
        return resolveStoreIds(expandByAncestors(contextDeptIds(user)));
    }

    private Set<Long> contextCompanyIds(AuthUser user) {
        Set<Long> expanded = expandByAncestors(contextDeptIds(user));
        Set<Long> companyIds = new HashSet<>(resolveCompanyIds(expanded));
        Set<Long> storeIds = resolveStoreIds(expanded);
        if (!storeIds.isEmpty()) {
            storeMapper.selectList(Wrappers.<Store>lambdaQuery()
                            .select(Store::getCompanyId)
                            .in(Store::getId, storeIds)
                            .eq(Store::getIsDeleted, 0))
                    .stream()
                    .map(Store::getCompanyId)
                    .filter(Objects::nonNull)
                    .forEach(companyIds::add);
        }
        return companyIds;
    }

    private Set<Long> expandByAncestors(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptySet();
        }
        Set<Long> expanded = new HashSet<>(ids);
        for (OrgDeptVO dept : orgDeptService.listAll()) {
            if (dept.getAncestors() == null || dept.getAncestors().isBlank()) {
                continue;
            }
            boolean hit = Arrays.stream(dept.getAncestors().split(","))
                    .map(String::trim)
                    .filter(value -> !value.isEmpty())
                    .map(Long::valueOf)
                    .anyMatch(ids::contains);
            if (hit && dept.getId() != null) {
                expanded.add(dept.getId());
            }
        }
        return expanded;
    }
}
