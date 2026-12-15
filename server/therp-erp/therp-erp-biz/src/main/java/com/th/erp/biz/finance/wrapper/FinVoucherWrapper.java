package com.th.erp.biz.finance.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.finance.dto.query.FinVoucherQuery;
import com.th.erp.api.finance.entity.FinVoucher;
import com.th.erp.api.finance.vo.FinVoucherVO;
import com.th.erp.biz.platform.service.QueryScopeSupport;

/**
 * 会计凭证查询与展示转换
 */
public class FinVoucherWrapper extends BaseEntityWrapper<FinVoucher, FinVoucherVO> {

    public static FinVoucherWrapper build() {
        return new FinVoucherWrapper();
    }

    @Override
    public FinVoucherVO vo(FinVoucher entity) {
        return BeanUtil.copy(entity, FinVoucherVO.class);
    }

    public LambdaQueryWrapper<FinVoucher> lambda(FinVoucherQuery query) {
        return QueryScopeSupport.apply(Wrappers.<FinVoucher>lambdaQuery(), query,
                        FinVoucher::getCompanyId, null, FinVoucher::getCreateUser)
                .eq(ObjUtil.isNotEmpty(query.getCompanyId()), FinVoucher::getCompanyId, query.getCompanyId())
                .like(StrUtil.isNotBlank(query.getVoucherNo()), FinVoucher::getVoucherNo, query.getVoucherNo())
                .eq(StrUtil.isNotBlank(query.getPeriod()), FinVoucher::getPeriod, query.getPeriod())
                .eq(ObjUtil.isNotEmpty(query.getSourceType()), FinVoucher::getSourceType, query.getSourceType())
                .eq(ObjUtil.isNotEmpty(query.getSourceId()), FinVoucher::getSourceId, query.getSourceId())
                .eq(ObjUtil.isNotEmpty(query.getStatus()), FinVoucher::getStatus, query.getStatus())
                .ge(ObjUtil.isNotEmpty(query.getStartDate()), FinVoucher::getVoucherDate, query.getStartDate())
                .le(ObjUtil.isNotEmpty(query.getEndDate()), FinVoucher::getVoucherDate, query.getEndDate())
                .orderByDesc(FinVoucher::getVoucherDate)
                .orderByDesc(FinVoucher::getId);
    }
}
