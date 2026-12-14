package com.th.erp.biz.ai.gateway;

import com.th.common.core.exception.ServiceException;
import com.th.erp.api.ai.entity.AiModelConfig;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AiGatewayTest {

    @Test
    void rejectsCallWhenModelDisabled() {
        AiGateway gateway = new AiGateway(RestClient.builder().build());
        ReflectionTestUtils.setField(gateway, "globalEnabled", true);
        ReflectionTestUtils.setField(gateway, "baseUrl", "https://example.invalid/v1");
        ReflectionTestUtils.setField(gateway, "apiKey", "test-key");
        AiModelConfig config = new AiModelConfig();
        config.setStatus(0);
        config.setModelCode("test-model");
        config.setTemperature(BigDecimal.valueOf(0.2));

        ServiceException error = assertThrows(ServiceException.class,
                () -> gateway.call(config, "system", "user", List.of("lines")));
        assert error.getCode() == 50301;
    }

    @Test
    void usesModelConfiguredBaseUrlReference() {
        AiGateway gateway = new AiGateway(RestClient.builder().build());
        ReflectionTestUtils.setField(gateway, "baseUrl", "https://fallback.invalid/v1");
        ReflectionTestUtils.setField(gateway, "apiKey", "fallback-key");
        assertEquals("https://fallback.invalid/v1",
                ReflectionTestUtils.invokeMethod(gateway, "resolveRef", null, "https://fallback.invalid/v1"));
    }
}
