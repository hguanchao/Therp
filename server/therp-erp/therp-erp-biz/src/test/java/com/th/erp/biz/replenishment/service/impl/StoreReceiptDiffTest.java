package com.th.erp.biz.replenishment.service.impl;

import com.th.common.core.constant.IntConst;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.replenishment.entity.InventoryTransfer;
import com.th.erp.api.replenishment.entity.InventoryTransferLine;
import com.th.erp.api.replenishment.entity.ReplenishmentRequest;
import com.th.erp.api.replenishment.entity.StoreReceipt;
import com.th.erp.api.replenishment.entity.StoreReceiptLine;
import com.th.erp.biz.inventory.service.InventoryService;
import com.th.erp.biz.masterdata.service.IStoreService;
import com.th.erp.biz.platform.service.AuditLogService;
import com.th.erp.biz.platform.service.DataScopeService;
import com.th.erp.biz.platform.service.ErpConfigService;
import com.th.erp.biz.platform.service.SequenceService;
import com.th.erp.biz.replenishment.mapper.InventoryTransferLineMapper;
import com.th.erp.biz.replenishment.mapper.InventoryTransferMapper;
import com.th.erp.biz.replenishment.mapper.ReplenishmentRequestMapper;
import com.th.erp.biz.replenishment.mapper.StoreReceiptLineMapper;
import com.th.erp.biz.replenishment.mapper.StoreReceiptMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StoreReceiptDiffTest {

    @Mock
    private StoreReceiptLineMapper lineMapper;
    @Mock
    private StoreReceiptMapper receiptMapper;
    @Mock
    private InventoryTransferMapper transferMapper;
    @Mock
    private InventoryTransferLineMapper transferLineMapper;
    @Mock
    private ReplenishmentRequestMapper requestMapper;
    @Mock
    private IStoreService storeService;
    @Mock
    private InventoryService inventoryService;
    @Mock
    private SequenceService sequenceService;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private DataScopeService dataScopeService;
    @Mock
    private ErpConfigService configService;
    @InjectMocks
    private StoreReceiptServiceImpl service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "baseMapper", receiptMapper);
    }

    @Test
    void confirmingShortReceiptClosesTransferAndMarksRequestReceived() {
        StoreReceipt receipt = new StoreReceipt();
        receipt.setId(10L);
        receipt.setCompanyId(1L);
        receipt.setStoreId(1L);
        receipt.setTransferId(20L);
        receipt.setStatus(ErpStatus.StoreReceipt.DRAFT);

        StoreReceiptLine line = new StoreReceiptLine();
        line.setId(11L);
        line.setReceiptId(10L);
        line.setTransferLineId(30L);
        line.setProductId(5L);
        line.setBatchId(0L);
        line.setQty(new BigDecimal("8"));
        line.setDiffQty(new BigDecimal("2"));
        line.setDiffReason(1);

        InventoryTransfer transfer = new InventoryTransfer();
        transfer.setId(20L);
        transfer.setCompanyId(1L);
        transfer.setRequestId(40L);
        transfer.setToWarehouseId(2L);
        transfer.setStatus(ErpStatus.Transfer.SHIPPED);

        InventoryTransferLine transferLine = new InventoryTransferLine();
        transferLine.setId(30L);
        transferLine.setTransferId(20L);
        transferLine.setProductId(5L);
        transferLine.setBatchId(0L);
        transferLine.setQty(new BigDecimal("10"));
        transferLine.setReceivedQty(BigDecimal.ZERO);
        transferLine.setDiffQty(BigDecimal.ZERO);
        transferLine.setUnitCost(BigDecimal.ONE);

        ReplenishmentRequest request = new ReplenishmentRequest();
        request.setId(40L);
        request.setStatus(ErpStatus.Replenishment.SHIPPED);

        when(receiptMapper.selectForUpdate(10L)).thenReturn(receipt);
        when(receiptMapper.selectById(10L)).thenReturn(receipt);
        when(configService.decimal("ERP_STORE_RECEIPT_DIFF_THRESHOLD", BigDecimal.ZERO))
                .thenReturn(new BigDecimal("5"));
        when(lineMapper.listByReceiptId(10L)).thenReturn(List.of(line));
        when(transferMapper.selectForUpdate(20L)).thenReturn(transfer);
        when(transferLineMapper.selectById(30L)).thenReturn(transferLine);
        when(transferLineMapper.listByTransferId(20L)).thenReturn(List.of(transferLine));
        when(requestMapper.selectById(40L)).thenReturn(request);

        service.confirm(10L);

        assertEquals(new BigDecimal("8"), transferLine.getReceivedQty());
        assertEquals(new BigDecimal("2"), transferLine.getDiffQty());
        assertEquals(ErpStatus.Transfer.RECEIVED, transfer.getStatus());
        assertEquals(ErpStatus.Replenishment.RECEIVED, request.getStatus());
    }
}
