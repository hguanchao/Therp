package com.th.erp.biz.masterdata.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.masterdata.dto.query.SupplierQuery;
import com.th.erp.api.masterdata.entity.Supplier;
import com.th.erp.api.masterdata.vo.SupplierVO;

/**
 * 供应商查询与展示转换
 */
public class SupplierWrapper extends BaseEntityWrapper<Supplier, SupplierVO> {

    public static SupplierWrapper build() {
        return new SupplierWrapper();
    }

    @Override
    public SupplierVO vo(Supplier entity) {
        return BeanUtil.copy(entity, SupplierVO.class);
    }

    public LambdaQueryWrapper<Supplier> lambda(SupplierQuery query) {
        String code = query.getCode();
        String name = query.getName();
        String contactName = query.getContactName();
        Integer status = query.getStatus();
        return Wrappers.<Supplier>lambdaQuery()
                .like(StrUtil.isNotBlank(code), Supplier::getCode, code)
                .like(StrUtil.isNotBlank(name), Supplier::getName, name)
                .like(StrUtil.isNotBlank(contactName), Supplier::getContactName, contactName)
                .eq(ObjUtil.isNotEmpty(status), Supplier::getStatus, status)
                .orderByDesc(Supplier::getCreateTime);
    }
}
