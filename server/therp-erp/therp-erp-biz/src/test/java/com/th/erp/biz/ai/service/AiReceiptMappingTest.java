package com.th.erp.biz.ai.service;

import com.th.common.security.utils.AuthUtil;
import com.th.common.core.utils.JsonUtil;
import com.th.erp.api.ai.entity.AiSuggestion;
import com.th.erp.api.ai.vo.AiReceiptExtractVO;
import com.th.erp.api.procurement.entity.PurchaseOrder;
import com.th.erp.biz.ai.gateway.AiGateway;
import com.th.erp.biz.ai.mapper.AiCallLogMapper;
import com.th.erp.biz.ai.mapper.AiSuggestionMapper;
import com.th.erp.biz.platform.service.DataScopeService;
import com.th.erp.biz.platform.service.ErpConfigService;
import com.th.erp.biz.procurement.mapper.PurchaseOrderMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import tools.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class AiReceiptMappingTest {

    @Mock
    private AiGateway aiGateway;
    @Mock
    private AiCallLogMapper callLogMapper;
    @Mock
    private AiSuggestionMapper suggestionMapper;
    @Mock
    private DataScopeService dataScopeService;
    @Mock
    private ErpConfigService configService;
    @Mock
    private PurchaseOrderMapper purchaseOrderMapper;
    @InjectMocks
    private AiService aiService;

    @BeforeEach
    void setUpJson() {
        new JsonUtil(new ObjectMapper());
    }

    @Test
    void mapsModelDraftAndRecordsSuggestionAfterScopeValidation() {
        PurchaseOrder order = new PurchaseOrder();
        order.setId(9L);
        order.setCompanyId(1L);
        order.setOrderNo("PO-1");
        when(purchaseOrderMapper.selectById(9L)).thenReturn(order);
        when(aiGateway.isConfigured()).thenReturn(true);
        when(configService.bool("AI_SCENE_ENABLED", true)).thenReturn(true);
        when(configService.integer("AI_DAILY_LIMIT", 1000)).thenReturn(1000);
        when(aiGateway.call(anyString(), anyString(), any(), any(), any(), any())).thenReturn(Map.of(
                "draft", Map.of(
                        "supplierName", "测试供应商",
                        "deliveryNoteNo", "DN-1",
                        "lines", List.of(Map.of(
                                "productCode", "P001",
                                "qty", 2,
                                "batchNo", "B001",
                                "confidence", new BigDecimal("0.60"))))));
        when(suggestionMapper.insert(any(AiSuggestion.class))).thenAnswer(invocation -> {
            ((AiSuggestion) invocation.getArgument(0)).setId(30L);
            return 1;
        });

        try (MockedStatic<AuthUtil> auth = mockStatic(AuthUtil.class)) {
            auth.when(AuthUtil::getUserId).thenReturn(1L);
            AiReceiptExtractVO result = aiService.extractReceipt(receiptBody());

            assertNotNull(result.getDraft());
            assertEquals("测试供应商", result.getDraft().getSupplierName());
            assertEquals("P001", result.getDraft().getLines().get(0).getProductCode());
            assertEquals(new BigDecimal("0.60"), result.getConfidence());
            assertEquals(30L, result.getSuggestionId());
            verify(dataScopeService).requireCompany(1L);
        }
    }

    private com.th.erp.api.ai.dto.AiReceiptExtractDTO receiptBody() {
        com.th.erp.api.ai.dto.AiReceiptExtractDTO body =
                new com.th.erp.api.ai.dto.AiReceiptExtractDTO();
        body.setPurchaseOrderId(9L);
        return body;
    }
}
