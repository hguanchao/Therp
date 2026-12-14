package com.th.erp.biz.ai.gateway;

import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.JsonUtil;
import com.th.common.core.utils.StrUtil;
import com.th.erp.api.ai.entity.AiModelConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * OpenAI 兼容模型网关
 *
 * <p>模型地址和密钥只通过环境变量引用，配置表保存引用名而非明文；
 * 未配置、超时和输出不合法分别映射为 AI_001、AI_002 和 AI_003。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AiGateway {

    private static final int AI_NOT_CONFIGURED = 50301;
    private static final int AI_TIMEOUT = 50401;
    private static final int AI_INVALID_OUTPUT = 42201;

    private final RestClient restClient;

    @Value("${therp.ai.base-url:}")
    private String baseUrl;

    @Value("${therp.ai.api-key:${AI_API_KEY:}}")
    private String apiKey;

    @Value("${therp.ai.global-enabled:true}")
    private boolean globalEnabled;

    public boolean isConfigured() {
        return globalEnabled && StrUtil.isNotBlank(baseUrl) && StrUtil.isNotBlank(apiKey);
    }

    public Map<String, Object> call(AiModelConfig config, String systemPrompt, String userPrompt,
                                    List<String> allowedFields) {
        if (config == null || config.getStatus() != 1) {
            throw new ServiceException(AI_NOT_CONFIGURED, "AI 模型未配置或已关闭，请手工完成当前操作");
        }
        String url = resolveRef(config.getBaseUrlRef(), baseUrl);
        String key = resolveRef(config.getApiKeyRef(), apiKey);
        if (StrUtil.isBlank(url) || StrUtil.isBlank(key)) {
            throw new ServiceException(AI_NOT_CONFIGURED, "AI 模型未配置或已关闭，请手工完成当前操作");
        }
        if (!url.endsWith("/chat/completions")) {
            url = url.replaceAll("/+$", "") + "/chat/completions";
        }
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("model", config.getModelCode());
        request.put("temperature", config.getTemperature() == null ? BigDecimal.valueOf(0.2) : config.getTemperature());
        request.put("max_tokens", config.getMaxTokens() == null ? 2000 : config.getMaxTokens());
        request.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userPrompt)));
        String response;
        try {
            JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(
                    HttpClient.newBuilder().connectTimeout(resolveTimeout(config)).build());
            requestFactory.setReadTimeout(resolveTimeout(config));
            response = restClient.mutate()
                    .requestFactory(requestFactory)
                    .build()
                    .post()
                    .uri(url)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + key)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(JsonUtil.toJson(request))
                    .retrieve()
                    .body(String.class);
        } catch (org.springframework.web.client.ResourceAccessException e) {
            Throwable cause = e.getCause();
            while (cause != null) {
                if (cause instanceof java.net.http.HttpTimeoutException) {
                    throw new ServiceException(AI_TIMEOUT, "AI 调用超时，请手工完成当前操作");
                }
                cause = cause.getCause();
            }
            if (e.getCause() instanceof java.net.SocketTimeoutException) {
                throw new ServiceException(AI_TIMEOUT, "AI 调用超时，请手工完成当前操作");
            }
            throw new ServiceException(AI_INVALID_OUTPUT, "AI 服务暂不可用，请手工完成当前操作");
        } catch (org.springframework.web.client.RestClientResponseException e) {
            log.warn("AI gateway HTTP error, status={}", e.getStatusCode().value());
            throw new ServiceException(AI_INVALID_OUTPUT, "AI 服务响应异常，请手工完成当前操作");
        }
        return parseObject(response, allowedFields);
    }

    private String resolveRef(String reference, String fallback) {
        if (StrUtil.isBlank(reference)) {
            return fallback;
        }
        String value = System.getenv(reference);
        return StrUtil.isBlank(value) ? fallback : value;
    }

    private Duration resolveTimeout(AiModelConfig config) {
        int millis = config.getTimeoutMs() == null ? 30_000 : config.getTimeoutMs();
        return Duration.ofMillis(millis);
    }

    private Map<String, Object> parseObject(String response, List<String> allowedFields) {
        try {
            var root = JsonUtil.readTree(response);
            String content = root.get("choices").get(0).get("message").get("content").asString();
            var node = JsonUtil.readTree(content);
            Map<String, Object> result = JsonUtil.toBean(node, new tools.jackson.core.type.TypeReference<>() {
            });
            if (result == null) {
                throw new IllegalArgumentException("empty output");
            }
            result.keySet().removeIf(key -> !allowedFields.contains(key));
            return result;
        } catch (Exception e) {
            log.warn("AI gateway output rejected: {}", e.getMessage());
            throw new ServiceException(AI_INVALID_OUTPUT, "AI 输出格式不合法，请手工完成当前操作");
        }
    }
}
