package com.th.erp.biz.retail.service;

import com.th.common.jdbc.base.IService;
import com.th.erp.api.retail.dto.PosShiftCloseDTO;
import com.th.erp.api.retail.dto.PosShiftOpenDTO;
import com.th.erp.api.retail.entity.PosShift;
import com.th.erp.api.retail.vo.PosShiftVO;

/**
 * POS 班次服务
 */
public interface IPosShiftService extends IService<PosShift> {

    PosShiftVO open(PosShiftOpenDTO body);

    PosShiftVO close(Long id, PosShiftCloseDTO body);

    PosShiftVO detail(Long id);

    PosShiftVO current(Long storeId);
}
