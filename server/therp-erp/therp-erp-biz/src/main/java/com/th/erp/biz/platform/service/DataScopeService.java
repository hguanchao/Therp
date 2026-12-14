package com.th.erp.biz.platform.service;

import com.th.common.core.constant.IntConst;
import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.security.model.AuthUser;
import com.th.common.security.utils.AuthUtil;
import com.th.erp.api.masterdata.entity.Store;
import com.th.erp.biz.masterdata.mapper.StoreMapper;
import com.th.erp.api.platform.vo.OrgDeptVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Arrays;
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
    private final IOrgDeptService orgDeptService;

    public boolean isUnrestricted(AuthUser user) {
        return user == null || IntConst.ONE.equals(user.getIsSuper()) || Boolean.TRUE.equals(user.getDataAll());
    }

    public Set<Long> deptIds(AuthUser user) {
        return user == null || CollUtil.isEmpty(user.getDataDeptIds())
                ? Collections.emptySet() : user.getDataDeptIds();
    }

    public Set<Long> accessibleCompanyIds(AuthUser user) {
        Set<Long> deptIds = deptIds(user);
        if (deptIds.isEmpty()) {
            return Collections.emptySet();
        }
        deptIds = expandByAncestors(deptIds);
        Set<Long> companyIds = new HashSet<>(deptIds);
        List<Store> stores = storeMapper.selectList(Wrappers
                .<Store>lambdaQuery().in(Store::getId, deptIds).eq(Store::getIsDeleted, 0));
        stores.stream().map(Store::getCompanyId).filter(ObjUtil::isNotEmpty).forEach(companyIds::add);
        return companyIds;
    }

    public void requireCompany(Long companyId) {
        if (companyId == null) {
            throw new ServiceException("所属公司不能为空");
        }
        AuthUser user = AuthUtil.getUser();
        if (isUnrestricted(user)) {
            return;
        }
        if (deptIds(user).isEmpty()) {
            throw new ServiceException("当前账号未配置组织数据范围");
        }
        if (!accessibleCompanyIds(user).contains(companyId)) {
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
        Set<Long> rawDeptIds = deptIds(user);
        if (rawDeptIds.isEmpty()) {
            throw new ServiceException("当前账号未配置组织数据范围");
        }
        Set<Long> deptIds = expandByAncestors(rawDeptIds);
        if (deptIds.contains(storeId)) {
            return;
        }
        Store store = storeMapper.selectById(storeId);
        if (store == null || store.getIsDeleted() != null && store.getIsDeleted() == 1) {
            throw new ServiceException("门店不存在");
        }
        requireCompany(store.getCompanyId());
        throw new ServiceException("无权访问该门店数据");
    }

    public boolean allowsCompany(AuthUser user, Long companyId) {
        if (isUnrestricted(user)) {
            return true;
        }
        if (deptIds(user).isEmpty()) {
            return false;
        }
        if (companyId == null) {
            return false;
        }
        return accessibleCompanyIds(user).contains(companyId);
    }

    public boolean allowsStore(AuthUser user, Long storeId, Long companyId) {
        if (isUnrestricted(user)) {
            return true;
        }
        Set<Long> deptIds = expandByAncestors(deptIds(user));
        if (storeId != null && deptIds.contains(storeId)) {
            return true;
        }
        if (deptIds(user).isEmpty()) {
            return false;
        }
        return companyId != null && allowsCompany(user, companyId);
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
