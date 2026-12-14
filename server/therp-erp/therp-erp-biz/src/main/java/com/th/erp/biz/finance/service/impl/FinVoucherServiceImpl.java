package com.th.erp.biz.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.base.ServiceImpl;
import com.th.erp.api.finance.dto.query.FinVoucherQuery;
import com.th.erp.api.finance.entity.FinAccount;
import com.th.erp.api.finance.entity.FinVoucher;
import com.th.erp.api.finance.entity.FinVoucherLine;
import com.th.erp.api.finance.vo.FinVoucherVO;
import com.th.erp.biz.finance.mapper.FinAccountMapper;
import com.th.erp.biz.finance.mapper.FinVoucherLineMapper;
import com.th.erp.biz.finance.mapper.FinVoucherMapper;
import com.th.erp.biz.finance.service.IFinVoucherService;
import com.th.erp.biz.finance.service.VoucherService;
import com.th.erp.biz.finance.wrapper.FinVoucherWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 会计凭证查询与操作服务实现
 */
@Service
@RequiredArgsConstructor
public class FinVoucherServiceImpl extends ServiceImpl<FinVoucherMapper, FinVoucher>
        implements IFinVoucherService {

    private final FinVoucherLineMapper lineMapper;
    private final FinAccountMapper accountMapper;
    private final VoucherService voucherService;

    @Override
    public IPage<FinVoucherVO> pageList(FinVoucherQuery query) {
        FinVoucherWrapper wrapper = FinVoucherWrapper.build();
        LambdaQueryWrapper<FinVoucher> lambda = wrapper.lambda(query);
        if (query.getAccountId() != null) {
            List<Long> voucherIds = lineMapper.selectList(Wrappers.<FinVoucherLine>lambdaQuery()
                            .eq(FinVoucherLine::getAccountId, query.getAccountId()))
                    .stream()
                    .map(FinVoucherLine::getVoucherId)
                    .distinct()
                    .toList();
            if (voucherIds.isEmpty()) {
                return new Page<>(query.getCurrent(), query.getSize(), 0);
            }
            lambda.in(FinVoucher::getId, voucherIds);
        }
        return wrapper.pageVo(page(com.th.common.jdbc.provider.Page.create(query), lambda));
    }

    @Override
    public FinVoucherVO detail(Long id) {
        FinVoucher voucher = getById(id);
        if (voucher == null) {
            throw new ServiceException("会计凭证不存在");
        }
        FinVoucherVO vo = BeanUtil.copy(voucher, FinVoucherVO.class);
        List<FinVoucherLine> lines = lineMapper.selectList(Wrappers.<FinVoucherLine>lambdaQuery()
                .eq(FinVoucherLine::getVoucherId, id)
                .orderByAsc(FinVoucherLine::getLineNo));
        Map<Long, FinAccount> accounts = accountMapper.selectBatchIds(lines.stream()
                        .map(FinVoucherLine::getAccountId)
                        .distinct()
                        .toList())
                .stream()
                .collect(Collectors.toMap(FinAccount::getId, Function.identity()));
        vo.setLines(lines.stream().map(line -> {
            FinVoucherVO.Line item = BeanUtil.copy(line, FinVoucherVO.Line.class);
            FinAccount account = accounts.get(line.getAccountId());
            if (account != null) {
                item.setAccountCode(account.getCode());
                item.setAccountName(account.getName());
            }
            return item;
        }).toList());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FinVoucherVO post(Long id) {
        return detail(voucherService.post(id).getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FinVoucherVO reverse(Long id, String reason) {
        if (StrUtil.isBlank(reason)) {
            throw new ServiceException("凭证红冲原因不能为空");
        }
        return detail(voucherService.reverse(id, reason).getId());
    }
}
