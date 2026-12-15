package com.th.erp.biz.masterdata.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.masterdata.dto.query.CompanyQuery;
import com.th.erp.api.masterdata.entity.Company;
import com.th.erp.api.masterdata.vo.CompanyVO;
import com.th.erp.biz.platform.service.QueryScopeSupport;

/**
 * 公司查询与展示转换
 */
public class CompanyWrapper extends BaseEntityWrapper<Company, CompanyVO> {

    public static CompanyWrapper build() {
        return new CompanyWrapper();
    }

    @Override
    public CompanyVO vo(Company entity) {
        return BeanUtil.copy(entity, CompanyVO.class);
    }

    public LambdaQueryWrapper<Company> lambda(CompanyQuery query) {
        String code = query.getCode();
        String name = query.getName();
        Integer status = query.getStatus();
        return QueryScopeSupport.apply(Wrappers.<Company>lambdaQuery(), query,
                        Company::getId, null, Company::getCreateUser)
                .like(StrUtil.isNotBlank(code), Company::getCode, code)
                .like(StrUtil.isNotBlank(name), Company::getName, name)
                .eq(ObjUtil.isNotEmpty(status), Company::getStatus, status)
                .orderByDesc(Company::getCreateTime);
    }
}
