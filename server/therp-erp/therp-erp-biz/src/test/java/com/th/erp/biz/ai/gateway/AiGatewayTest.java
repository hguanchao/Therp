package com.th.erp.biz.ai.gateway;

import com.th.common.ai.config.props.AiProperties;
import com.th.common.core.exception.ServiceException;
import com.th.erp.biz.ai.model.AiModelResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;

import java.net.http.HttpTimeoutException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AiGatewayTest {

    private static final String SYSTEM_PROMPT = "测试系统提示词";
    private static final String VALID_OUTPUT =
            "{\"reportType\":1,\"companyId\":2,\"startDate\":\"2026-12-01\",\"endDate\":\"2026-12-15\"}";

    private ChatModel chatModel;
    private AiProperties aiProperties;
    private AiGateway gateway;

    @BeforeEach
    void setUp() {
        chatModel = mock(ChatModel.class);
        when(chatModel.getOptions()).thenReturn(OpenAiChatOptions.builder().build());
        aiProperties = new AiProperties();
        aiProperties.setEnable(true);
        aiProperties.setSystemPrompt(SYSTEM_PROMPT);
        gateway = new AiGateway(ChatClient.create(chatModel), aiProperties);
    }

    @Test
    void rejectsCallWhenAiIsDisabled() {
        aiProperties.setEnable(false);

        ServiceException error = assertThrows(ServiceException.class,
                () -> gateway.call("用户提示词", AiModelResult.ReportQuery.class));

        assertEquals(50301, error.getCode());
        verifyNoInteractions(chatModel);
    }

    @Test
    void returnsStructuredResultAndAppendsSchemaToUserPrompt() {
        when(chatModel.call(any(Prompt.class))).thenReturn(response(VALID_OUTPUT));

        AiModelResult.ReportQuery result = gateway.call(
                "查询门店销售", AiModelResult.ReportQuery.class);

        assertEquals(1, result.getReportType());
        assertEquals(2L, result.getCompanyId());
        ArgumentCaptor<Prompt> captor = ArgumentCaptor.forClass(Prompt.class);
        verify(chatModel).call(captor.capture());
        Prompt prompt = captor.getValue();
        assertEquals(SYSTEM_PROMPT, prompt.getSystemMessage().getText());
        assertTrue(prompt.getUserMessage().getText().contains("JSON Schema"));
        assertTrue(prompt.getUserMessage().getText().contains("reportType"));
    }

    @Test
    void retriesWhenModelReturnsBlankContent() {
        when(chatModel.call(any(Prompt.class)))
                .thenReturn(response("   "), response(VALID_OUTPUT));

        AiModelResult.ReportQuery result = gateway.call(
                "查询门店销售", AiModelResult.ReportQuery.class);

        assertNotNull(result);
        verify(chatModel, times(2)).call(any(Prompt.class));
    }

    @Test
    void rejectsOutputAfterValidationRetriesExhausted() {
        when(chatModel.call(any(Prompt.class))).thenReturn(response("not json"));

        ServiceException error = assertThrows(ServiceException.class,
                () -> gateway.call("查询门店销售", AiModelResult.ReportQuery.class));

        assertEquals(42201, error.getCode());
        verify(chatModel, times(4)).call(any(Prompt.class));
    }

    @Test
    void reportsModelTimeout() {
        when(chatModel.call(any(Prompt.class)))
                .thenThrow(new RuntimeException(new HttpTimeoutException("timeout")));

        ServiceException error = assertThrows(ServiceException.class,
                () -> gateway.call("查询门店销售", AiModelResult.ReportQuery.class));

        assertEquals(50401, error.getCode());
    }

    private ChatResponse response(String content) {
        return new ChatResponse(List.of(new Generation(new AssistantMessage(content))));
    }
}
