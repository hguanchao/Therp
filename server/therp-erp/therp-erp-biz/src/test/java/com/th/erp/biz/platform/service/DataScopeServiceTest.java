package com.th.erp.biz.platform.service;

import com.th.common.core.exception.ServiceException;
import com.th.common.security.utils.AuthUtil;
import com.th.common.security.model.AuthUser;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
@ExtendWith(MockitoExtension.class)
class DataScopeServiceTest {

    @Mock
    private StoreMapper storeMapper;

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

    private AuthUser user(Set<Long> deptIds) {
        AuthUser user = new AuthUser();
        user.setId(1L);
        user.setIsSuper(0);
        user.setDataAll(false);
        user.setDataDeptIds(deptIds);
        return user;
    }
}
