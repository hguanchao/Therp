package com.th.erp.biz.masterdata.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.BaseEntityWrapper;
import com.th.erp.api.masterdata.dto.query.ProductBarcodeQuery;
import com.th.erp.api.masterdata.entity.ProductBarcode;
import com.th.erp.api.masterdata.vo.ProductBarcodeVO;

/**
 * 商品条码查询与展示转换
 */
public class ProductBarcodeWrapper extends BaseEntityWrapper<ProductBarcode, ProductBarcodeVO> {

    public static ProductBarcodeWrapper build() {
        return new ProductBarcodeWrapper();
    }

    @Override
    public ProductBarcodeVO vo(ProductBarcode entity) {
        return BeanUtil.copy(entity, ProductBarcodeVO.class);
    }

    public LambdaQueryWrapper<ProductBarcode> lambda(ProductBarcodeQuery query) {
        Long productId = query.getProductId();
        String barcode = query.getBarcode();
        String unit = query.getUnit();
        Integer status = query.getStatus();
        return Wrappers.<ProductBarcode>lambdaQuery()
                .eq(ObjUtil.isNotEmpty(productId), ProductBarcode::getProductId, productId)
                .like(StrUtil.isNotBlank(barcode), ProductBarcode::getBarcode, barcode)
                .like(StrUtil.isNotBlank(unit), ProductBarcode::getUnit, unit)
                .eq(ObjUtil.isNotEmpty(status), ProductBarcode::getStatus, status)
                .orderByDesc(ProductBarcode::getCreateTime);
    }
}
