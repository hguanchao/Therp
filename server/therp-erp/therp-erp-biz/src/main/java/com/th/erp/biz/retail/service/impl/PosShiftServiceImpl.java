package com.th.erp.biz.retail.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.DateUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.ServiceImpl;
import com.th.common.security.utils.AuthUtil;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.masterdata.entity.Store;
import com.th.erp.api.retail.dto.PosShiftCloseDTO;
import com.th.erp.api.retail.dto.PosShiftOpenDTO;
import com.th.erp.api.retail.entity.PosShift;
import com.th.erp.api.retail.vo.PosShiftVO;
import com.th.erp.biz.common.util.AmountUtil;
import com.th.erp.biz.masterdata.service.IStoreService;
import com.th.erp.biz.platform.service.AuditLogService;
import com.th.erp.biz.platform.service.DataScopeService;
import com.th.erp.biz.platform.service.SequenceService;
import com.th.erp.biz.retail.mapper.PosPaymentMapper;
import com.th.erp.biz.retail.mapper.PosShiftMapper;
import com.th.erp.biz.retail.service.IPosShiftService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;

/**
 * POS 班次服务实现
 */
@Service
@RequiredArgsConstructor
public class PosShiftServiceImpl extends ServiceImpl<PosShiftMapper, PosShift> implements IPosShiftService {

    private final IStoreService storeService;
    private final PosPaymentMapper paymentMapper;
    private final SequenceService sequenceService;
    private final AuditLogService auditLogService;
    private final DataScopeService dataScopeService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PosShiftVO open(PosShiftOpenDTO body) {
        dataScopeService.requireStore(body.getStoreId());
        Store store = storeService.getById(body.getStoreId());
        if (store == null || !Integer.valueOf(1).equals(store.getStatus())) {
            throw new ServiceException("门店不存在或已停用");
        }
        if (body.getCompanyId() != null && !body.getCompanyId().equals(store.getCompanyId())) {
            throw new ServiceException("门店不属于所选公司");
        }
        Long userId = AuthUtil.getUserId();
        PosShiftMapper.ShiftQuery openQuery = new PosShiftMapper.ShiftQuery();
        openQuery.setStoreId(body.getStoreId());
        openQuery.setUserId(userId);
        PosShift existing = getBaseMapper().selectOpen(openQuery);
        if (existing != null) {
            throw new ServiceException(40908, "当前收银员在该门店已有未关班次");
        }
        PosShift shift = new PosShift();
        shift.setCompanyId(store.getCompanyId());
        shift.setStoreId(store.getId());
        shift.setShiftNo(sequenceService.nextNo(store.getCompanyId(), ErpStatus.SequenceType.POS_SHIFT,
                "SH", DateUtil.format(new Date(), DateUtil.PURE_DATE_PATTERN)));
        shift.setUserId(userId);
        shift.setStatus(ErpStatus.PosShift.OPEN);
        shift.setOpeningCash(AmountUtil.nvl(body.getOpeningCash()));
        shift.setExpectedCash(AmountUtil.nvl(body.getOpeningCash()));
        shift.setActualCash(BigDecimal.ZERO);
        shift.setCashDiff(BigDecimal.ZERO);
        shift.setOpenedAt(new Date());
        save(shift);
        auditLogService.record(shift.getCompanyId(), shift.getStoreId(), ErpStatus.AuditBizType.POS_SHIFT,
                shift.getId(), ErpStatus.AuditAction.CREATE, null, shift);
        return BeanUtil.copy(shift, PosShiftVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PosShiftVO close(Long id, PosShiftCloseDTO body) {
        PosShift shift = getBaseMapper().selectForUpdate(id);
        if (shift == null) {
            throw new ServiceException("班次不存在");
        }
        dataScopeService.requireStore(shift.getStoreId());
        if (shift.getStatus() == ErpStatus.PosShift.CLOSED || shift.getStatus() == ErpStatus.PosShift.SETTLED) {
            return BeanUtil.copy(shift, PosShiftVO.class);
        }
        if (shift.getStatus() != ErpStatus.PosShift.OPEN) {
            throw new ServiceException(40908, "班次未开班或已关闭");
        }
        BigDecimal cashPayments = AmountUtil.nvl(paymentMapper.sumCashByShift(id));
        BigDecimal expectedCash = AmountUtil.nvl(shift.getOpeningCash()).add(cashPayments);
        BigDecimal actualCash = AmountUtil.nvl(body.getActualCash());
        shift.setExpectedCash(expectedCash);
        shift.setActualCash(actualCash);
        shift.setCashDiff(actualCash.subtract(expectedCash));
        if (shift.getCashDiff().signum() != 0 && StrUtil.isBlank(body.getCashDiffReason())) {
            throw new ServiceException("现金存在差异时必须填写差异原因");
        }
        shift.setCashDiffReason(StrUtil.isBlank(body.getCashDiffReason()) ? null : body.getCashDiffReason().trim());
        shift.setStatus(ErpStatus.PosShift.CLOSED);
        shift.setClosedAt(new Date());
        updateById(shift);
        auditLogService.record(shift.getCompanyId(), shift.getStoreId(), ErpStatus.AuditBizType.POS_SHIFT,
                id, ErpStatus.AuditAction.CONFIRM, null, shift);
        return BeanUtil.copy(shift, PosShiftVO.class);
    }

    @Override
    public PosShiftVO detail(Long id) {
        PosShift shift = getById(id);
        if (shift == null) {
            throw new ServiceException("班次不存在");
        }
        dataScopeService.requireStore(shift.getStoreId());
        return BeanUtil.copy(shift, PosShiftVO.class);
    }

    @Override
    public PosShiftVO current(Long storeId) {
        dataScopeService.requireStore(storeId);
        PosShift shift = getOne(Wrappers.<PosShift>lambdaQuery()
                .eq(PosShift::getStoreId, storeId)
                .eq(PosShift::getUserId, AuthUtil.getUserId())
                .eq(PosShift::getStatus, ErpStatus.PosShift.OPEN)
                .orderByDesc(PosShift::getOpenedAt)
                .last("LIMIT 1"));
        return shift == null ? null : BeanUtil.copy(shift, PosShiftVO.class);
    }
}
