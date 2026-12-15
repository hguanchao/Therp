package com.th.erp.biz.platform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.jdbc.provider.Query;
import com.th.erp.api.masterdata.entity.Company;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class QueryScopeSupportTest {

    @BeforeAll
    static void initTableInfo() {
        org.apache.ibatis.session.Configuration configuration = new org.apache.ibatis.session.Configuration();
        org.apache.ibatis.builder.MapperBuilderAssistant assistant =
                new org.apache.ibatis.builder.MapperBuilderAssistant(configuration, Company.class.getName());
        TableInfoHelper.initTableInfo(assistant, Company.class);
    }

    @Test
    void combinesVisibilityAndSelfScopeWithOr() {
        Query query = new Query();
        query.setAllowedCompanyIds(Set.of(1L));
        query.setSelfUserId(9L);
        LambdaQueryWrapper<Company> wrapper = QueryScopeSupport.apply(
                Wrappers.<Company>lambdaQuery(), query, Company::getId, null, Company::getCreateUser);

        String sql = wrapper.getSqlSegment();
        assertTrue(sql.contains("id IN"));
        assertTrue(sql.toUpperCase().contains("OR"));
        assertTrue(sql.toLowerCase().contains("create"));
    }

    @Test
    void emptySentinelStillProducesExplicitFilter() {
        Query query = new Query();
        query.setAllowedStoreIds(Set.of(-1L));
        LambdaQueryWrapper<Company> wrapper = QueryScopeSupport.apply(
                Wrappers.<Company>lambdaQuery(), query, null, Company::getId, Company::getCreateUser);

        String sql = wrapper.getSqlSegment();
        assertTrue(sql.contains("id IN"));
        assertTrue(!sql.toLowerCase().contains("create"));
    }
}
