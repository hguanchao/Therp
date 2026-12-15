package com.th.erp.biz.replenishment.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.replenishment.dto.query.ReplenishmentRequestQuery;
import com.th.erp.api.replenishment.entity.ReplenishmentRequest;
import com.th.erp.api.replenishment.vo.ReplenishmentRequestVO;
import com.th.erp.biz.platform.service.QueryScopeSupport;

public class ReplenishmentRequestWrapper
        extends BaseEntityWrapper<ReplenishmentRequest, ReplenishmentRequestVO> {

    public static ReplenishmentRequestWrapper build() {
        return new ReplenishmentRequestWrapper();
    }

    @Override
    public ReplenishmentRequestVO vo(ReplenishmentRequest entity) {
        return BeanUtil.copy(entity, ReplenishmentRequestVO.class);
    }

    public LambdaQueryWrapper<ReplenishmentRequest> lambda(ReplenishmentRequestQuery query) {
        return QueryScopeSupport.apply(Wrappers.<ReplenishmentRequest>lambdaQuery(), query,
                        ReplenishmentRequest::getCompanyId, ReplenishmentRequest::getStoreId,
                        ReplenishmentRequest::getCreateUser)
                .eq(ObjUtil.isNotEmpty(query.getCompanyId()), ReplenishmentRequest::getCompanyId, query.getCompanyId())
                .eq(ObjUtil.isNotEmpty(query.getStoreId()), ReplenishmentRequest::getStoreId, query.getStoreId())
                .like(StrUtil.isNotBlank(query.getRequestNo()), ReplenishmentRequest::getRequestNo, query.getRequestNo())
                .eq(ObjUtil.isNotEmpty(query.getStatus()), ReplenishmentRequest::getStatus, query.getStatus())
                .ge(ObjUtil.isNotEmpty(query.getStartDate()), ReplenishmentRequest::getRequestDate, query.getStartDate())
                .le(ObjUtil.isNotEmpty(query.getEndDate()), ReplenishmentRequest::getRequestDate, query.getEndDate())
                .orderByDesc(ReplenishmentRequest::getCreateTime);
    }
}
