package com.th.erp.biz.platform.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.th.common.core.exception.ServiceException;
import com.th.common.security.utils.AuthUtil;
import com.th.common.security.model.AuthUser;
import com.th.erp.api.masterdata.entity.Store;
import com.th.erp.api.platform.vo.OrgDeptVO;
import com.th.common.jdbc.provider.Query;
import com.th.erp.biz.masterdata.mapper.CompanyMapper;
import com.th.erp.biz.masterdata.mapper.StoreMapper;
import org.mockito.Mockito;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
@ExtendWith(MockitoExtension.class)
class DataScopeServiceTest {

    @Mock
    private StoreMapper storeMapper;

    @Mock
    private CompanyMapper companyMapper;

    @Mock
    private IOrgDeptService orgDeptService;

    @InjectMocks
    private DataScopeService service;

    @Test
    void companyOutsideDeptScopeIsRejected() {
        AuthUser user = user(Set.of());
        try (var mocked = Mockito.mockStatic(AuthUtil.class)) {
            mocked.when(AuthUtil::getUser).thenReturn(user);
            assertThrows(ServiceException.class, () -> service.requireCompany(10L));
        }
    }

    @Test
    void storeInsideDeptScopeIsAllowed() {
        AuthUser user = user(Set.of(30L));
        Mockito.when(orgDeptService.listAll()).thenReturn(List.of());
        try (var mocked = Mockito.mockStatic(AuthUtil.class)) {
            mocked.when(AuthUtil::getUser).thenReturn(user);
            assertDoesNotThrow(() -> service.requireStore(30L));
        }
    }

    @Test
    void storeIsMatchedByOrgDeptCode() {
        org.apache.ibatis.session.Configuration configuration = new org.apache.ibatis.session.Configuration();
        org.apache.ibatis.builder.MapperBuilderAssistant assistant =
                new org.apache.ibatis.builder.MapperBuilderAssistant(configuration, Store.class.getName());
        TableInfoHelper.initTableInfo(assistant, Store.class);
        AuthUser user = user(Set.of(30L));
        Store store = new Store();
        store.setId(77L);
        store.setCode("STORE-A");
        Mockito.when(orgDeptService.listAll()).thenReturn(List.of());
        Mockito.when(orgDeptService.listByIds(Set.of(30L)))
                .thenReturn(List.of(orgDept(30L, "STORE-A")));
        Mockito.when(storeMapper.selectList(Mockito.<Wrapper<Store>>any())).thenReturn(List.of(store));
        Mockito.when(storeMapper.selectById(77L)).thenReturn(store);
        try (var mocked = Mockito.mockStatic(AuthUtil.class)) {
            mocked.when(AuthUtil::getUser).thenReturn(user);
            assertEquals(Set.of(77L), service.accessibleStoreIds(user));
            assertDoesNotThrow(() -> service.requireStore(77L));
        }
    }

    @Test
    void emptyScopeUsesSentinelAndKeepsSelfFilter() {
        AuthUser user = user(Set.of());
        user.setId(9L);
        user.setDataSelf(true);
        try (var mocked = Mockito.mockStatic(AuthUtil.class)) {
            mocked.when(AuthUtil::getUser).thenReturn(user);
            Query query = new Query();

            service.applyStoreScope(query);

            assertEquals(Set.of(-1L), query.getAllowedStoreIds());
            assertEquals(9L, query.getSelfUserId());
        }
    }

    @Test
    void contextDeptAllowsStoreAccessForSelfUser() {
        org.apache.ibatis.session.Configuration configuration = new org.apache.ibatis.session.Configuration();
        org.apache.ibatis.builder.MapperBuilderAssistant assistant =
                new org.apache.ibatis.builder.MapperBuilderAssistant(configuration, Store.class.getName());
        TableInfoHelper.initTableInfo(assistant, Store.class);
        AuthUser user = user(Set.of());
        user.setContextDeptIds(Set.of(30L));
        Mockito.when(orgDeptService.listAll()).thenReturn(List.of());
        Mockito.when(orgDeptService.listByIds(Set.of(30L)))
                .thenReturn(List.of(orgDept(30L, "STORE-A")));
        Store store = new Store();
        store.setId(77L);
        store.setCompanyId(1L);
        store.setCode("STORE-A");
        Mockito.when(storeMapper.selectList(Mockito.<Wrapper<Store>>any())).thenReturn(List.of(store));
        try (var mocked = Mockito.mockStatic(AuthUtil.class)) {
            mocked.when(AuthUtil::getUser).thenReturn(user);
            assertDoesNotThrow(() -> service.requireStore(77L));
        }
    }

    private OrgDeptVO orgDept(Long id, String code) {
        OrgDeptVO dept = new OrgDeptVO();
        dept.setId(id);
        dept.setCode(code);
        return dept;
    }

    private AuthUser user(Set<Long> deptIds) {
        AuthUser user = new AuthUser();
        user.setId(1L);
        user.setIsSuper(0);
        user.setDataAll(false);
        user.setDataDeptIds(deptIds);
        return user;
    }
}
