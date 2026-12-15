package com.th.erp.biz.settlement.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.ServiceImpl;
import com.th.common.jdbc.provider.Page;
import com.th.common.security.utils.AuthUtil;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.finance.entity.FinVoucher;
import com.th.erp.api.masterdata.entity.Store;
import com.th.erp.api.settlement.dto.SettlementCreateDTO;
import com.th.erp.api.settlement.dto.SettlementDiffApproveDTO;
import com.th.erp.api.settlement.dto.SettlementReconcileDTO;
import com.th.erp.api.settlement.dto.SettlementReopenDTO;
import com.th.erp.api.settlement.dto.query.SettlementQuery;
import com.th.erp.api.settlement.entity.DailySettlement;
import com.th.erp.api.settlement.entity.DailySettlementDiff;
import com.th.erp.api.settlement.entity.DailySettlementPayment;
import com.th.erp.api.settlement.entity.PaymentStatement;
import com.th.erp.api.settlement.vo.DailySettlementVO;
import com.th.erp.api.settlement.vo.PaymentStatementImportVO;
import com.th.erp.api.settlement.vo.PaymentStatementVO;
import com.th.erp.biz.common.util.AmountUtil;
import com.th.erp.biz.finance.mapper.FinVoucherMapper;
import com.th.erp.biz.finance.model.VoucherLineSpec;
import com.th.erp.biz.finance.service.VoucherService;
import com.th.erp.biz.masterdata.service.IStoreService;
import com.th.erp.biz.platform.service.AuditLogService;
import com.th.erp.biz.platform.service.DataScopeService;
import com.th.erp.biz.retail.mapper.PosPaymentMapper;
import com.th.erp.biz.retail.mapper.PosSaleMapper;
import com.th.erp.biz.retail.mapper.PosShiftMapper;
import com.th.erp.biz.settlement.mapper.DailySettlementDiffMapper;
import com.th.erp.biz.settlement.mapper.DailySettlementMapper;
import com.th.erp.biz.settlement.mapper.DailySettlementPaymentMapper;
import com.th.erp.biz.settlement.mapper.PaymentStatementMapper;
import com.th.erp.biz.settlement.model.PaymentSum;
import com.th.erp.biz.settlement.model.SaleSummary;
import com.th.erp.biz.settlement.service.IDailySettlementService;
import com.th.erp.biz.settlement.wrapper.SettlementWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * 日结对账服务实现
 */
@Service
@RequiredArgsConstructor
public class DailySettlementServiceImpl extends ServiceImpl<DailySettlementMapper, DailySettlement>
        implements IDailySettlementService {

    private final DailySettlementPaymentMapper paymentMapper;
    private final DailySettlementDiffMapper diffMapper;
    private final PaymentStatementMapper statementMapper;
    private final PosSaleMapper saleMapper;
    private final PosPaymentMapper posPaymentMapper;
    private final PosShiftMapper shiftMapper;
    private final FinVoucherMapper voucherMapper;
    private final IStoreService storeService;
    private final VoucherService voucherService;
    private final AuditLogService auditLogService;
    private final DataScopeService dataScopeService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DailySettlementVO createOrGet(SettlementCreateDTO body) {
        dataScopeService.requireStore(body.getStoreId());
        Store store = requireStore(body.getStoreId());
        Date bizDate = startOfDay(body.getBizDate());
        DailySettlementMapper.DailyQuery dailyQuery = new DailySettlementMapper.DailyQuery();
        dailyQuery.setStoreId(store.getId());
        dailyQuery.setBizDate(bizDate);
        DailySettlement existing = getBaseMapper().findByStoreDate(dailyQuery);
        if (existing != null && existing.getStatus() != ErpStatus.Settlement.REVERSED) {
            return detail(existing.getId());
        }
        validateCanSettle(store.getId(), bizDate, existing == null ? -1L : existing.getId());
        PosSaleMapper.SaleQuery saleQuery = new PosSaleMapper.SaleQuery();
        saleQuery.setStoreId(store.getId());
        saleQuery.setBizDate(bizDate);
        SaleSummary summary = saleMapper.summary(saleQuery);
        Map<Integer, BigDecimal> expected = expectedPayments(store.getId(), bizDate);
        DailySettlement daily = existing;
        if (daily == null) {
            daily = new DailySettlement();
            daily.setCompanyId(store.getCompanyId());
            daily.setStoreId(store.getId());
            daily.setBizDate(bizDate);
            daily.setStatus(ErpStatus.Settlement.RECONCILING);
            daily.setVersion(0);
            fillSummary(daily, summary, expected);
            save(daily);
        } else {
            daily.setStatus(ErpStatus.Settlement.RECONCILING);
            daily.setActualCash(BigDecimal.ZERO);
            daily.setCashDiff(BigDecimal.ZERO);
            daily.setTotalDiff(BigDecimal.ZERO);
            daily.setConfirmedBy(null);
            daily.setConfirmedAt(null);
            daily.setVoucherId(null);
            daily.setVersion((daily.getVersion() == null ? 0 : daily.getVersion()) + 1);
            fillSummary(daily, summary, expected);
            updateById(daily);
            paymentMapper.deleteByDailyId(daily.getId());
            diffMapper.deleteByDailyId(daily.getId());
        }
        createPaymentRows(daily, expected);
        auditLogService.record(daily.getCompanyId(), daily.getStoreId(), ErpStatus.AuditBizType.SETTLEMENT,
                daily.getId(), existing == null ? ErpStatus.AuditAction.CREATE : ErpStatus.AuditAction.UPDATE,
                null, body);
        return detail(daily.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DailySettlementVO reconcile(Long id, SettlementReconcileDTO body) {
        DailySettlement daily = getBaseMapper().selectForUpdate(id);
        if (daily == null) {
            throw new ServiceException("日结单不存在");
        }
        dataScopeService.requireStore(daily.getStoreId());
        if (daily.getStatus() == ErpStatus.Settlement.POSTED
                || daily.getStatus() == ErpStatus.Settlement.CONFIRMED) {
            throw new ServiceException(40912, "日结已确认，不能重复对账");
        }
        if (daily.getStatus() == ErpStatus.Settlement.REVERSED) {
            throw new ServiceException("日结已反结账，请重新创建日结");
        }
        Map<Integer, SettlementReconcileDTO.Payment> provided = new HashMap<>();
        if (body.getPayments() != null) {
            for (SettlementReconcileDTO.Payment payment : body.getPayments()) {
                if (provided.put(payment.getMethod(), payment) != null) {
                    throw new ServiceException("支付方式重复");
                }
            }
        }
        List<DailySettlementPayment> rows = paymentMapper.listByDailyId(id);
        Map<Integer, BigDecimal> statementAmounts = statementMapper.listByStoreDate(
                        statementQuery(daily.getStoreId(), daily.getBizDate()))
                .stream()
                .collect(Collectors.groupingBy(PaymentStatement::getPaymentMethod,
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, PaymentStatement::getAmount,
                                BigDecimal::add)));
        BigDecimal totalDiff = BigDecimal.ZERO;
        BigDecimal cashDiff = BigDecimal.ZERO;
        for (DailySettlementPayment row : rows) {
            BigDecimal actual;
            String remark = null;
            if (row.getPaymentMethod() == ErpStatus.PaymentMethod.CASH) {
                actual = AmountUtil.nvl(body.getActualCash());
                SettlementReconcileDTO.Payment cash = provided.get(ErpStatus.PaymentMethod.CASH);
                if (cash != null && cash.getActualAmount().compareTo(actual) != 0) {
                    throw new ServiceException("现金实际金额与实收现金不一致");
                }
            } else {
                SettlementReconcileDTO.Payment payment = provided.get(row.getPaymentMethod());
                BigDecimal imported = statementAmounts.get(row.getPaymentMethod());
                if (payment != null) {
                    actual = AmountUtil.nvl(payment.getActualAmount());
                    remark = payment.getRemark();
                } else if (imported != null) {
                    actual = imported;
                    remark = "按支付流水自动汇总";
                } else {
                    actual = AmountUtil.nvl(row.getExpectedAmount());
                }
            }
            BigDecimal difference = actual.subtract(AmountUtil.nvl(row.getExpectedAmount()));
            row.setActualAmount(actual);
            row.setDifference(difference);
            row.setRemark(remark);
            paymentMapper.updateById(row);
            totalDiff = totalDiff.add(difference);
            if (row.getPaymentMethod() == ErpStatus.PaymentMethod.CASH) {
                cashDiff = difference;
            }
        }
        daily.setActualCash(AmountUtil.nvl(body.getActualCash()));
        daily.setCashDiff(cashDiff);
        daily.setTotalDiff(totalDiff);
        diffMapper.deleteByDailyId(id);
        if (totalDiff.signum() != 0) {
            if (StrUtil.isBlank(body.getDifferenceReason())) {
                throw new ServiceException("差异不为0时必须填写差异原因");
            }
            for (DailySettlementPayment row : rows) {
                if (AmountUtil.nvl(row.getDifference()).signum() == 0) {
                    continue;
                }
                DailySettlementDiff diff = new DailySettlementDiff();
                diff.setDailyId(id);
                diff.setPaymentMethod(row.getPaymentMethod());
                diff.setDifference(row.getDifference());
                diff.setReason(body.getDifferenceReason());
                diff.setStatus(ErpStatus.DiffStatus.PENDING);
                diff.setAppliedBy(AuthUtil.getUserId());
                diffMapper.insert(diff);
            }
            daily.setStatus(ErpStatus.Settlement.DIFF_PENDING);
        } else {
            daily.setStatus(ErpStatus.Settlement.RECONCILING);
        }
        daily.setVersion((daily.getVersion() == null ? 0 : daily.getVersion()) + 1);
        updateById(daily);
        auditLogService.record(daily.getCompanyId(), daily.getStoreId(), ErpStatus.AuditBizType.SETTLEMENT,
                id, ErpStatus.AuditAction.UPDATE, null, body);
        return detail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DailySettlementVO approveDiff(Long id, SettlementDiffApproveDTO body) {
        DailySettlement daily = getBaseMapper().selectForUpdate(id);
        if (daily == null) {
            throw new ServiceException("日结单不存在");
        }
        dataScopeService.requireStore(daily.getStoreId());
        List<DailySettlementDiff> diffs = diffMapper.listPendingByDailyId(id);
        if (diffs.isEmpty()) {
            return detail(id);
        }
        int status = Boolean.TRUE.equals(body.getApproved())
                ? ErpStatus.DiffStatus.APPROVED : ErpStatus.DiffStatus.REJECTED;
        for (DailySettlementDiff diff : diffs) {
            diff.setStatus(status);
            diff.setApprovedBy(AuthUtil.getUserId());
            diff.setApprovedAt(new Date());
            diffMapper.updateById(diff);
        }
        daily.setStatus(Boolean.TRUE.equals(body.getApproved())
                ? ErpStatus.Settlement.RECONCILING : ErpStatus.Settlement.DIFF_PENDING);
        daily.setVersion((daily.getVersion() == null ? 0 : daily.getVersion()) + 1);
        updateById(daily);
        auditLogService.record(daily.getCompanyId(), daily.getStoreId(), ErpStatus.AuditBizType.SETTLEMENT,
                id, ErpStatus.AuditAction.APPROVE, null, body);
        return detail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DailySettlementVO confirm(Long id) {
        DailySettlement daily = getBaseMapper().selectForUpdate(id);
        if (daily == null) {
            throw new ServiceException("日结单不存在");
        }
        dataScopeService.requireStore(daily.getStoreId());
        if (daily.getStatus() == ErpStatus.Settlement.POSTED
                || daily.getStatus() == ErpStatus.Settlement.CONFIRMED) {
            return detail(id);
        }
        if (daily.getStatus() == ErpStatus.Settlement.DIFF_PENDING) {
            throw new ServiceException("存在未审批差异，不能确认日结");
        }
        if (daily.getStatus() != ErpStatus.Settlement.RECONCILING) {
            throw new ServiceException("当前日结状态不允许确认");
        }
        validateCanSettle(daily.getStoreId(), daily.getBizDate(), daily.getId());
        if (AmountUtil.nvl(daily.getTotalDiff()).signum() != 0) {
            long pending = diffMapper.countUnapprovedByDailyId(id);
            if (pending > 0) {
                throw new ServiceException("差异尚未审批通过，不能确认日结");
            }
        }
        List<DailySettlementPayment> payments = paymentMapper.listByDailyId(id);
        FinVoucher voucher = generateVoucher(daily, payments);
        if (voucher != null) {
            daily.setVoucherId(voucher.getId());
        }
        PosSaleMapper.SaleQuery bindQuery = new PosSaleMapper.SaleQuery();
        bindQuery.setStoreId(daily.getStoreId());
        bindQuery.setBizDate(daily.getBizDate());
        bindQuery.setDailyId(daily.getId());
        saleMapper.bindDaily(bindQuery);
        PosShiftMapper.ShiftQuery settledQuery = new PosShiftMapper.ShiftQuery();
        settledQuery.setStoreId(daily.getStoreId());
        settledQuery.setBizDate(daily.getBizDate());
        shiftMapper.markSettled(settledQuery);
        daily.setStatus(ErpStatus.Settlement.POSTED);
        daily.setConfirmedBy(AuthUtil.getUserId());
        daily.setConfirmedAt(new Date());
        daily.setVersion((daily.getVersion() == null ? 0 : daily.getVersion()) + 1);
        updateById(daily);
        auditLogService.record(daily.getCompanyId(), daily.getStoreId(), ErpStatus.AuditBizType.SETTLEMENT,
                id, ErpStatus.AuditAction.CONFIRM, null, daily);
        return detail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DailySettlementVO reopen(Long id, SettlementReopenDTO body) {
        DailySettlement daily = getBaseMapper().selectForUpdate(id);
        if (daily == null) {
            throw new ServiceException("日结单不存在");
        }
        dataScopeService.requireStore(daily.getStoreId());
        if (daily.getStatus() == ErpStatus.Settlement.REVERSED) {
            return detail(id);
        }
        if (daily.getStatus() != ErpStatus.Settlement.POSTED
                && daily.getStatus() != ErpStatus.Settlement.CONFIRMED) {
            throw new ServiceException("仅已确认日结可以反结账");
        }
        if (daily.getVoucherId() != null) {
            FinVoucher voucher = voucherMapper.selectById(daily.getVoucherId());
            if (voucher != null && voucher.getStatus() == ErpStatus.Voucher.POSTED) {
                voucherService.reverse(daily.getVoucherId(), body.getReason());
            } else {
                voucherService.cancelDraft(daily.getVoucherId());
            }
        }
        saleMapper.unbindDaily(daily.getId());
        PosShiftMapper.ShiftQuery closedQuery = new PosShiftMapper.ShiftQuery();
        closedQuery.setStoreId(daily.getStoreId());
        closedQuery.setBizDate(daily.getBizDate());
        shiftMapper.markClosed(closedQuery);
        daily.setStatus(ErpStatus.Settlement.REVERSED);
        daily.setVersion((daily.getVersion() == null ? 0 : daily.getVersion()) + 1);
        updateById(daily);
        auditLogService.record(daily.getCompanyId(), daily.getStoreId(), ErpStatus.AuditBizType.SETTLEMENT,
                id, ErpStatus.AuditAction.REVERSE, null, body);
        return detail(id);
    }

    @Override
    public IPage<DailySettlementVO> pageList(SettlementQuery query) {
        dataScopeService.applyStoreScope(query);
        SettlementWrapper wrapper = SettlementWrapper.build();
        return wrapper.pageVo(page(Page.create(query), wrapper.lambda(query)));
    }

    @Override
    public DailySettlementVO detail(Long id) {
        DailySettlement daily = getById(id);
        if (daily == null) {
            throw new ServiceException("日结单不存在");
        }
        dataScopeService.requireStore(daily.getStoreId());
        DailySettlementVO vo = BeanUtil.copy(daily, DailySettlementVO.class);
        vo.setPayments(paymentMapper.listByDailyId(id)
                .stream()
                .map(payment -> BeanUtil.copy(payment, DailySettlementVO.Payment.class))
                .toList());
        vo.setDiffs(diffMapper.listByDailyId(id)
                .stream()
                .map(diff -> BeanUtil.copy(diff, DailySettlementVO.Diff.class))
                .toList());
        if (daily.getVoucherId() != null) {
            FinVoucher voucher = voucherMapper.selectById(daily.getVoucherId());
            if (voucher != null) {
                vo.setVoucherNo(voucher.getVoucherNo());
            }
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PaymentStatementImportVO importStatements(Long id, MultipartFile file) {
        DailySettlement daily = getById(id);
        if (daily == null) {
            throw new ServiceException("日结单不存在");
        }
        dataScopeService.requireStore(daily.getStoreId());
        if (daily.getStatus() == ErpStatus.Settlement.POSTED
                || daily.getStatus() == ErpStatus.Settlement.CONFIRMED
                || daily.getStatus() == ErpStatus.Settlement.REVERSED) {
            throw new ServiceException("当前日结状态不允许导入支付流水");
        }
        if (file == null || file.isEmpty()) {
            throw new ServiceException("导入文件不能为空");
        }
        String filename = file.getOriginalFilename();
        int total = 0;
        int imported = 0;
        int duplicated = 0;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            int lineNo = 0;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                String value = line.replace("\uFEFF", "").trim();
                if (value.isEmpty()) {
                    continue;
                }
                String[] columns = value.split(",", -1);
                if (isStatementHeader(columns[0])) {
                    continue;
                }
                if (columns.length < 4) {
                    throw new ServiceException("第" + lineNo + "行格式错误，应为：支付方式,交易号,金额,交易时间");
                }
                boolean timeFirst = columns[0].trim().matches("^\\d{4}-\\d{2}-\\d{2}.*");
                Integer method;
                String transactionNo = columns[1].trim();
                if (transactionNo.isEmpty() || transactionNo.length() > 64) {
                    throw new ServiceException("第" + lineNo + "行交易号不能为空且不能超过64个字符");
                }
                BigDecimal amount = parseStatementAmount(columns[2], lineNo);
                Date tradeTime;
                if (timeFirst) {
                    tradeTime = parseTradeTime(columns[0], lineNo);
                    method = parseStatementMethod(columns[3], lineNo);
                } else {
                    method = parseStatementMethod(columns[0], lineNo);
                    tradeTime = parseTradeTime(columns[3], lineNo);
                }
                total++;
                PaymentStatementMapper.StatementQuery duplicateQuery = new PaymentStatementMapper.StatementQuery();
                duplicateQuery.setMethod(method);
                duplicateQuery.setTransactionNo(transactionNo);
                long exists = statementMapper.countByMethodTransactionNo(duplicateQuery);
                if (exists > 0) {
                    duplicated++;
                    continue;
                }
                PaymentStatement statement = new PaymentStatement();
                statement.setId(IdWorker.getId());
                statement.setCompanyId(daily.getCompanyId());
                statement.setStoreId(daily.getStoreId());
                statement.setBizDate(daily.getBizDate());
                statement.setPaymentMethod(method);
                statement.setTransactionNo(transactionNo);
                statement.setAmount(amount);
                statement.setTradeTime(tradeTime);
                statement.setSourceFile(filename);
                statement.setImportedAt(new Date());
                statement.setCreateUser(AuthUtil.getUserId());
                statement.setUpdateUser(AuthUtil.getUserId());
                if (statementMapper.insertIfAbsent(statement) > 0) {
                    imported++;
                } else {
                    duplicated++;
                }
            }
        } catch (IOException e) {
            throw new ServiceException("读取导入文件失败");
        }
        if (total == 0) {
            throw new ServiceException("导入文件没有有效数据");
        }
        PaymentStatementImportVO result = new PaymentStatementImportVO();
        result.setTotal(total);
        result.setImported(imported);
        result.setDuplicated(duplicated);
        result.setMethodAmounts(statementMapper.listByStoreDate(
                statementQuery(daily.getStoreId(), daily.getBizDate()))
                .stream()
                .collect(Collectors.groupingBy(PaymentStatement::getPaymentMethod,
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, PaymentStatement::getAmount,
                                BigDecimal::add))));
        auditLogService.record(daily.getCompanyId(), daily.getStoreId(), ErpStatus.AuditBizType.SETTLEMENT,
                id, ErpStatus.AuditAction.UPDATE, null,
                "导入支付流水：" + filename + "，新增" + imported + "条，重复" + duplicated + "条");
        return result;
    }

    @Override
    public List<PaymentStatementVO> listStatements(Long id) {
        DailySettlement daily = getById(id);
        if (daily == null) {
            throw new ServiceException("日结单不存在");
        }
        dataScopeService.requireStore(daily.getStoreId());
        return statementMapper.listByStoreDate(statementQuery(daily.getStoreId(), daily.getBizDate()))
                .stream()
                .map(statement -> BeanUtil.copy(statement, PaymentStatementVO.class))
                .toList();
    }

    private boolean isStatementHeader(String value) {
        String header = value.replace("\uFEFF", "").trim();
        return header.equalsIgnoreCase("paymentMethod")
                || header.equalsIgnoreCase("payment_method")
                || header.equalsIgnoreCase("method")
                || header.equalsIgnoreCase("trade_time")
                || header.equalsIgnoreCase("tradeTime")
                || header.equals("交易时间")
                || header.equals("支付方式");
    }

    private Integer parseStatementMethod(String value, int lineNo) {
        String method = value.replace("\uFEFF", "").trim();
        if (method.equals("2") || method.equalsIgnoreCase("WECHAT")
                || method.equals("微信") || method.equals("微信支付")) {
            return ErpStatus.PaymentMethod.WECHAT;
        }
        if (method.equals("3") || method.equalsIgnoreCase("ALIPAY")
                || method.equals("支付宝")) {
            return ErpStatus.PaymentMethod.ALIPAY;
        }
        if (method.equals("1") || method.equalsIgnoreCase("CASH") || method.equals("现金")) {
            throw new ServiceException("第" + lineNo + "行：现金不支持流水导入，请手工盘点");
        }
        throw new ServiceException("第" + lineNo + "行支付方式不正确，仅支持微信或支付宝");
    }

    private BigDecimal parseStatementAmount(String value, int lineNo) {
        try {
            BigDecimal amount = new BigDecimal(value.trim());
            if (amount.signum() <= 0) {
                throw new ServiceException("第" + lineNo + "行金额必须大于0");
            }
            return amount;
        } catch (NumberFormatException e) {
            throw new ServiceException("第" + lineNo + "行金额格式不正确");
        }
    }

    private Date parseTradeTime(String value, int lineNo) {
        String text = value.replace("\uFEFF", "").trim();
        try {
            LocalDateTime time = text.length() == 10
                    ? LocalDate.parse(text).atStartOfDay()
                    : LocalDateTime.parse(text.replace(' ', 'T'));
            return Date.from(time.atZone(ZoneId.systemDefault()).toInstant());
        } catch (Exception e) {
            throw new ServiceException("第" + lineNo + "行交易时间格式不正确，应为 yyyy-MM-dd HH:mm:ss");
        }
    }

    private FinVoucher generateVoucher(DailySettlement daily, List<DailySettlementPayment> payments) {
        BigDecimal actualCash = AmountUtil.nvl(daily.getActualCash());
        BigDecimal nonCashActual = payments.stream()
                .filter(row -> row.getPaymentMethod() != ErpStatus.PaymentMethod.CASH)
                .map(row -> AmountUtil.nvl(row.getActualAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal revenue = AmountUtil.nvl(daily.getNetSales())
                .subtract(AmountUtil.nvl(daily.getTaxAmount()));
        List<VoucherLineSpec> lines = new ArrayList<>();
        addRuleLine(lines, daily.getCompanyId(), ErpStatus.FinRuleBizType.SALES,
                ErpStatus.AccountCode.CASH, "日结现金收款", actualCash);
        addRuleLine(lines, daily.getCompanyId(), ErpStatus.FinRuleBizType.SALES,
                ErpStatus.AccountCode.OTHER_MONEY, "日结微信/支付宝收款", nonCashActual);
        BigDecimal cashDiff = AmountUtil.nvl(daily.getCashDiff());
        BigDecimal paymentDiff = AmountUtil.nvl(daily.getTotalDiff()).subtract(cashDiff);
        addRuleLine(lines, daily.getCompanyId(), ErpStatus.FinRuleBizType.CASH_DIFF,
                ErpStatus.AccountCode.CASH_DIFF, "日结收银差异", cashDiff.negate());
        addRuleLine(lines, daily.getCompanyId(), ErpStatus.FinRuleBizType.PAYMENT_DIFF,
                ErpStatus.AccountCode.CASH_DIFF, "日结支付渠道差异", paymentDiff.negate());
        addRuleLine(lines, daily.getCompanyId(), ErpStatus.FinRuleBizType.SALES,
                ErpStatus.AccountCode.REVENUE, "日结销售收入", revenue.negate());
        addLine(lines, daily.getCompanyId(), ErpStatus.AccountCode.OUTPUT_TAX, "日结销项税额",
                AmountUtil.nvl(daily.getTaxAmount()).negate());
        addRuleLine(lines, daily.getCompanyId(), ErpStatus.FinRuleBizType.SALES_COST,
                ErpStatus.AccountCode.COST, "日结销售成本",
                AmountUtil.nvl(daily.getCostAmount()));
        addRuleLine(lines, daily.getCompanyId(), ErpStatus.FinRuleBizType.SALES_COST,
                ErpStatus.AccountCode.INVENTORY, "日结库存结转",
                AmountUtil.nvl(daily.getCostAmount()).negate());
        List<VoucherLineSpec> normalized = new ArrayList<>();
        for (VoucherLineSpec line : lines) {
            if (AmountUtil.nvl(line.debit()).signum() != 0
                    || AmountUtil.nvl(line.credit()).signum() != 0) {
                normalized.add(line);
            }
        }
        if (normalized.isEmpty()) {
            return null;
        }
        return voucherService.generate(daily.getCompanyId(), daily.getBizDate(),
                ErpStatus.VoucherSource.SETTLEMENT, daily.getId(), normalized);
    }

    private void addLine(List<VoucherLineSpec> lines, Long companyId, String code,
                         String summary, BigDecimal amount) {
        BigDecimal value = AmountUtil.nvl(amount);
        if (value.signum() == 0) {
            return;
        }
        var account = voucherService.account(companyId, code);
        if (value.signum() > 0) {
            lines.add(new VoucherLineSpec(account.getId(), summary, value, BigDecimal.ZERO, null, null));
        } else {
            lines.add(new VoucherLineSpec(account.getId(), summary, BigDecimal.ZERO, value.negate(), null, null));
        }
    }

    private void addRuleLine(List<VoucherLineSpec> lines, Long companyId, Integer bizType,
                             String fallbackCode, String summary, BigDecimal amount) {
        BigDecimal value = AmountUtil.nvl(amount);
        if (value.signum() == 0) {
            return;
        }
        boolean debit = value.signum() > 0;
        var account = voucherService.ruleAccount(companyId, bizType, debit, fallbackCode);
        if (debit) {
            lines.add(new VoucherLineSpec(account.getId(), summary, value, BigDecimal.ZERO, null, null));
        } else {
            lines.add(new VoucherLineSpec(account.getId(), summary, BigDecimal.ZERO, value.negate(), null, null));
        }
    }

    private void validateCanSettle(Long storeId, Date bizDate, Long dailyId) {
        if (shiftMapper.countOpenByStore(storeId) > 0) {
            throw new ServiceException(40911, "存在未关班班次，不能日结");
        }
        PosSaleMapper.SaleQuery saleQuery = new PosSaleMapper.SaleQuery();
        saleQuery.setStoreId(storeId);
        saleQuery.setBizDate(bizDate);
        if (saleMapper.countUnsynced(saleQuery) > 0) {
            throw new ServiceException("存在未同步或冲突的销售，不能日结");
        }
        saleQuery.setDailyId(dailyId);
        if (saleMapper.countSettledByOther(saleQuery) > 0) {
            throw new ServiceException("部分销售已被其他日结锁定");
        }
    }

    private Map<Integer, BigDecimal> expectedPayments(Long storeId, Date bizDate) {
        Map<Integer, BigDecimal> expected = new HashMap<>();
        expected.put(ErpStatus.PaymentMethod.CASH, BigDecimal.ZERO);
        expected.put(ErpStatus.PaymentMethod.WECHAT, BigDecimal.ZERO);
        expected.put(ErpStatus.PaymentMethod.ALIPAY, BigDecimal.ZERO);
        PosPaymentMapper.PaymentQuery paymentQuery = new PosPaymentMapper.PaymentQuery();
        paymentQuery.setStoreId(storeId);
        paymentQuery.setBizDate(bizDate);
        for (PaymentSum sum : posPaymentMapper.sumByStoreDate(paymentQuery)) {
            expected.put(sum.getMethod(), AmountUtil.nvl(sum.getAmount()));
        }
        return expected;
    }

    private void fillSummary(DailySettlement daily, SaleSummary summary,
                             Map<Integer, BigDecimal> expected) {
        daily.setGrossSales(AmountUtil.nvl(summary.getGrossSales()));
        daily.setReturnAmount(AmountUtil.nvl(summary.getReturnAmount()));
        daily.setNetSales(AmountUtil.nvl(summary.getNetSales()));
        daily.setTaxAmount(AmountUtil.nvl(summary.getTaxAmount()));
        daily.setCostAmount(AmountUtil.nvl(summary.getCostAmount()));
        daily.setExpectedCash(AmountUtil.nvl(expected.get(ErpStatus.PaymentMethod.CASH)));
        daily.setActualCash(daily.getExpectedCash());
        daily.setCashDiff(BigDecimal.ZERO);
        daily.setTotalDiff(BigDecimal.ZERO);
    }

    private void createPaymentRows(DailySettlement daily, Map<Integer, BigDecimal> expected) {
        for (Map.Entry<Integer, BigDecimal> entry : expected.entrySet()) {
            DailySettlementPayment payment = new DailySettlementPayment();
            payment.setDailyId(daily.getId());
            payment.setPaymentMethod(entry.getKey());
            payment.setExpectedAmount(AmountUtil.nvl(entry.getValue()));
            payment.setActualAmount(AmountUtil.nvl(entry.getValue()));
            payment.setDifference(BigDecimal.ZERO);
            paymentMapper.insert(payment);
        }
    }

    private Store requireStore(Long storeId) {
        Store store = storeService.getById(storeId);
        if (store == null || !Integer.valueOf(1).equals(store.getStatus())) {
            throw new ServiceException("门店不存在或已停用");
        }
        return store;
    }

    private Date startOfDay(Date date) {
        return Date.from(date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
                .atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private PaymentStatementMapper.StatementQuery statementQuery(Long storeId, Date bizDate) {
        PaymentStatementMapper.StatementQuery query = new PaymentStatementMapper.StatementQuery();
        query.setStoreId(storeId);
        query.setBizDate(bizDate);
        return query;
    }
}
