package com.th.erp.biz.ai.gateway;

import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.JsonUtil;
import com.th.erp.api.ai.entity.AiModelConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class AiGatewayTest {

    private ChatClient chatClient;
    private AiGateway gateway;

    @BeforeEach
    void setUp() {
        chatClient = Mockito.mock(ChatClient.class, Mockito.RETURNS_DEEP_STUBS);
        new JsonUtil(new tools.jackson.databind.ObjectMapper());
        gateway = new AiGateway(chatClient);
        ReflectionTestUtils.setField(gateway, "apiKey", "test-key");
    }

    @Test
    void rejectsCallWhenModelDisabled() {
        AiModelConfig config = new AiModelConfig();
        config.setStatus(0);
        config.setModelCode("test-model");
        config.setTemperature(BigDecimal.valueOf(0.2));

        ServiceException error = assertThrows(ServiceException.class,
                () -> gateway.call(config, "system", "user", List.of("lines")));
        assert error.getCode() == 50301;
    }

    @Test
    void rejectsCallWhenSpringAiApiKeyMissing() {
        ReflectionTestUtils.setField(gateway, "apiKey", "");
        AiModelConfig config = new AiModelConfig();
        config.setStatus(1);

        ServiceException error = assertThrows(ServiceException.class,
                () -> gateway.call(config, "system", "user", List.of("lines")));
        assert error.getCode() == 50301;
    }

    @Test
    void parsesAndFiltersModelOutput() {
        when(chatClient.prompt().system(anyString()).user(anyString()).call().content())
                .thenReturn("{\"supplierName\":\"供应商\",\"ignored\":\"secret\"}");
        AiModelConfig config = new AiModelConfig();
        config.setStatus(1);

        Map<String, Object> result = gateway.call(config, "system", "user", List.of("supplierName"));

        assertEquals(Map.of("supplierName", "供应商"), result);
        assertEquals("{\"supplierName\":\"供应商\"}", JsonUtil.toJson(new LinkedHashMap<>(result)));
    }
}
