package com.th.erp.biz.ai.service;

import com.th.common.security.utils.AuthUtil;
import com.th.common.core.utils.JsonUtil;
import com.th.common.core.exception.ServiceException;
import com.th.common.ai.config.props.AiProperties;
import com.th.erp.api.ai.entity.AiSuggestion;
import com.th.erp.api.ai.vo.AiReceiptExtractVO;
import com.th.erp.api.procurement.entity.PurchaseOrder;
import com.th.erp.biz.ai.gateway.AiGateway;
import com.th.erp.biz.ai.mapper.AiCallLogMapper;
import com.th.erp.biz.ai.mapper.AiSuggestionMapper;
import com.th.erp.biz.ai.model.AiModelResult;
import com.th.erp.biz.platform.service.DataScopeService;
import com.th.erp.biz.platform.service.ErpConfigService;
import com.th.erp.biz.procurement.mapper.PurchaseOrderMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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
    @Mock
    private AiProperties aiProperties;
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
        when(aiProperties.isEnable()).thenReturn(true);
        when(configService.integer("AI_DAILY_LIMIT", 1000)).thenReturn(1000);
        AiModelResult.ReceiptExtract modelOutput = receiptOutput();
        when(aiGateway.call(anyString(), eq(AiModelResult.ReceiptExtract.class), any(), any(), any()))
                .thenReturn(modelOutput);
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
            assertNotNull(result.getDraft().getLines().get(0).getProductionDate());
            assertEquals(new BigDecimal("0.60"), result.getConfidence());
            assertEquals(30L, result.getSuggestionId());
            verify(dataScopeService).requireCompany(1L);
            ArgumentCaptor<String> userPrompt = ArgumentCaptor.forClass(String.class);
            verify(aiGateway).call(userPrompt.capture(), eq(AiModelResult.ReceiptExtract.class),
                    any(), any(), any());
            assertTrue(userPrompt.getValue().contains("仅返回 JSON 对象"));
            assertTrue(userPrompt.getValue().contains("输入数据："));
        }
    }

    @Test
    void rejectsModelCallWhenAiIsDisabled() {
        when(aiProperties.isEnable()).thenReturn(false);

        ServiceException error = assertThrows(ServiceException.class,
                () -> aiService.extractReceipt(receiptBody()));

        assertEquals(50301, error.getCode());
        verifyNoInteractions(aiGateway, purchaseOrderMapper, configService);
    }

    private AiModelResult.ReceiptExtract receiptOutput() {
        AiModelResult.ReceiptLine line = new AiModelResult.ReceiptLine();
        line.setProductCode("P001");
        line.setQty(BigDecimal.valueOf(2));
        line.setBatchNo("B001");
        line.setProductionDate("2026-01-02");
        line.setConfidence(new BigDecimal("0.60"));
        AiModelResult.Draft draft = new AiModelResult.Draft();
        draft.setSupplierName("测试供应商");
        draft.setDeliveryNoteNo("DN-1");
        draft.setLines(java.util.List.of(line));
        AiModelResult.ReceiptExtract output = new AiModelResult.ReceiptExtract();
        output.setDraft(draft);
        return output;
    }

    private com.th.erp.api.ai.dto.AiReceiptExtractDTO receiptBody() {
        com.th.erp.api.ai.dto.AiReceiptExtractDTO body =
                new com.th.erp.api.ai.dto.AiReceiptExtractDTO();
        body.setPurchaseOrderId(9L);
        return body;
    }
}
