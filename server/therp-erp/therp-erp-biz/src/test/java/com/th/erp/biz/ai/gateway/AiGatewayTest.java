package com.th.erp.biz.ai.gateway;

import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.JsonUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.ObjectMapper;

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
        new JsonUtil(new ObjectMapper());
        gateway = new AiGateway(chatClient);
        ReflectionTestUtils.setField(gateway, "apiKey", "test-key");
    }

    @Test
    void rejectsCallWhenSpringAiApiKeyMissing() {
        ReflectionTestUtils.setField(gateway, "apiKey", "");

        ServiceException error = assertThrows(ServiceException.class,
                () -> gateway.call("system", "user", List.of("lines")));
        assert error.getCode() == 50301;
    }

    @Test
    void parsesAndFiltersModelOutput() {
        when(chatClient.prompt().system(anyString()).user(anyString()).call().content())
                .thenReturn("{\"supplierName\":\"供应商\",\"ignored\":\"secret\"}");
        Map<String, Object> result = gateway.call("system", "user", List.of("supplierName"));

        assertEquals(Map.of("supplierName", "供应商"), result);
        assertEquals("{\"supplierName\":\"供应商\"}", JsonUtil.toJson(new LinkedHashMap<>(result)));
    }
}
