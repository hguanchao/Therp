package com.th.erp.biz.platform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.th.common.jdbc.provider.Query;

/**
 * 将数据范围快照拼接到 MyBatis-Plus 查询条件。
 */
public final class QueryScopeSupport {

    private QueryScopeSupport() {
    }

    public static <T> LambdaQueryWrapper<T> apply(LambdaQueryWrapper<T> wrapper, Query query,
                                                  SFunction<T, Long> companyColumn,
                                                  SFunction<T, Long> storeColumn,
                                                  SFunction<T, Long> creatorColumn) {
        boolean companyScoped = query.getAllowedCompanyIds() != null && companyColumn != null;
        boolean storeScoped = query.getAllowedStoreIds() != null && storeColumn != null;
        boolean selfScoped = query.getSelfUserId() != null && creatorColumn != null;
        if (!companyScoped && !storeScoped && !selfScoped) {
            return wrapper;
        }
        return wrapper.and(scope -> {
            boolean hasScope = false;
            if (companyScoped) {
                scope.in(companyColumn, query.getAllowedCompanyIds());
                hasScope = true;
            }
            if (storeScoped) {
                scope.in(storeColumn, query.getAllowedStoreIds());
                hasScope = true;
            }
            if (selfScoped) {
                if (hasScope) {
                    scope.or().eq(creatorColumn, query.getSelfUserId());
                } else {
                    scope.eq(creatorColumn, query.getSelfUserId());
                }
            }
        });
    }
}
