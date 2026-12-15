package com.th.erp.biz.masterdata.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.masterdata.dto.query.ProductQuery;
import com.th.erp.api.masterdata.entity.Product;
import com.th.erp.api.masterdata.vo.ProductVO;

/**
 * 商品查询与展示转换
 */
public class ProductWrapper extends BaseEntityWrapper<Product, ProductVO> {

    public static ProductWrapper build() {
        return new ProductWrapper();
    }

    @Override
    public ProductVO vo(Product entity) {
        return BeanUtil.copy(entity, ProductVO.class);
    }

    public LambdaQueryWrapper<Product> lambda(ProductQuery query) {
        String code = query.getCode();
        String name = query.getName();
        String category = query.getCategory();
        String genericName = query.getGenericName();
        String manufacturer = query.getManufacturer();
        Integer prescriptionType = query.getPrescriptionType();
        Integer batchManaged = query.getBatchManaged();
        Integer status = query.getStatus();
        return Wrappers.<Product>lambdaQuery()
                .like(StrUtil.isNotBlank(code), Product::getCode, code)
                .like(StrUtil.isNotBlank(name), Product::getName, name)
                .like(StrUtil.isNotBlank(category), Product::getCategory, category)
                .like(StrUtil.isNotBlank(genericName), Product::getGenericName, genericName)
                .like(StrUtil.isNotBlank(manufacturer), Product::getManufacturer, manufacturer)
                .eq(ObjUtil.isNotEmpty(prescriptionType), Product::getPrescriptionType, prescriptionType)
                .eq(ObjUtil.isNotEmpty(batchManaged), Product::getBatchManaged, batchManaged)
                .eq(ObjUtil.isNotEmpty(status), Product::getStatus, status)
                .orderByDesc(Product::getCreateTime);
    }
}
