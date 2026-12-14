package com.th.erp.biz.replenishment.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.BeanUtil;
import com.th.common.jdbc.base.ServiceImpl;
import com.th.common.jdbc.provider.Page;
import com.th.erp.api.replenishment.dto.query.InTransitQuery;
import com.th.erp.api.replenishment.dto.query.InventoryTransferQuery;
import com.th.erp.api.replenishment.entity.InventoryTransfer;
import com.th.erp.api.replenishment.entity.InventoryTransferLine;
import com.th.erp.api.replenishment.vo.InventoryTransferVO;
import com.th.erp.api.replenishment.vo.InTransitVO;
import com.th.erp.biz.replenishment.mapper.InventoryTransferLineMapper;
import com.th.erp.biz.replenishment.mapper.InventoryTransferMapper;
import com.th.erp.biz.replenishment.service.IInventoryTransferService;
import com.th.erp.biz.replenishment.wrapper.InventoryTransferWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 调拨单查询服务实现
 */
@Service
@RequiredArgsConstructor
public class InventoryTransferServiceImpl extends ServiceImpl<InventoryTransferMapper, InventoryTransfer>
        implements IInventoryTransferService {

    private final InventoryTransferLineMapper lineMapper;

    @Override
    public IPage<InventoryTransferVO> pageList(InventoryTransferQuery query) {
        InventoryTransferWrapper wrapper = InventoryTransferWrapper.build();
        return wrapper.pageVo(page(Page.create(query), wrapper.lambda(query)));
    }

    @Override
    public InventoryTransferVO detail(Long id) {
        InventoryTransfer transfer = getById(id);
        if (transfer == null) {
            throw new ServiceException("调拨单不存在");
        }
        InventoryTransferVO vo = BeanUtil.copy(transfer, InventoryTransferVO.class);
        vo.setLines(BeanUtil.copy(lineMapper.listByTransferId(id), InventoryTransferVO.Line.class));
        return vo;
    }

    @Override
    public IPage<InTransitVO> pageInTransit(InTransitQuery query) {
        InventoryTransferLineMapper.TransferLineQuery lineQuery = new InventoryTransferLineMapper.TransferLineQuery();
        lineQuery.setStoreId(query.getStoreId());
        lineQuery.setRequestId(query.getRequestId());
        lineQuery.setProductId(query.getProductId());
        return lineMapper.pageInTransit(Page.create(query), lineQuery);
    }
}
