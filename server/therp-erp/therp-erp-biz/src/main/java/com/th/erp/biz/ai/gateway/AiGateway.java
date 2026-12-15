package com.th.erp.biz.ai.gateway;

import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.JsonUtil;
import com.th.common.core.utils.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeTypeUtils;
import tools.jackson.core.type.TypeReference;

import java.util.List;
import java.util.Map;
import java.net.http.HttpTimeoutException;
import java.util.concurrent.TimeoutException;
/**
 * Spring AI 模型网关
 *
 * <p>模型连接统一使用 Spring AI 标准配置 {@code spring.ai.openai.*}；
 * 未配置、超时和输出不合法分别映射为 AI_001、AI_002 和 AI_003。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AiGateway {

    private static final int AI_NOT_CONFIGURED = 50301;
    private static final int AI_TIMEOUT = 50401;
    private static final int AI_INVALID_OUTPUT = 42201;

    @Qualifier("OpenAiChatClient")
    private final ChatClient chatClient;

    @Value("${spring.ai.openai.api-key:}")
    private String apiKey;

    public boolean isConfigured() {
        return StrUtil.isNotBlank(apiKey);
    }

    public Map<String, Object> call(String systemPrompt, String userPrompt, List<String> allowedFields) {
        return call(systemPrompt, userPrompt, allowedFields, null, null, null);
    }

    public Map<String, Object> call(String systemPrompt, String userPrompt, List<String> allowedFields,
                                    byte[] fileData, String contentType, String fileName) {
        if (!isConfigured()) {
            throw new ServiceException(AI_NOT_CONFIGURED, "AI 模型未配置或已关闭，请手工完成当前操作");
        }
        String response;
        try {
            var request = chatClient.prompt().system(systemPrompt);
            if (fileData == null || fileData.length == 0) {
                request = request.user(userPrompt);
            } else {
                Media media = new Media(MimeTypeUtils.parseMimeType(contentType),
                        new ByteArrayResource(fileData) {
                            @Override
                            public String getFilename() {
                                return fileName;
                            }
                        });
                request = request.messages(UserMessage.builder().text(userPrompt).media(media).build());
            }
            response = request.call().content();
        } catch (Exception e) {
            if (isTimeout(e)) {
                throw new ServiceException(AI_TIMEOUT, "AI 调用超时，请手工完成当前操作");
            }
            log.warn("Spring AI 调用失败", e);
            throw new ServiceException(AI_INVALID_OUTPUT, "AI 服务响应异常，请手工完成当前操作");
        }
        return parseObject(response, allowedFields);
    }

    private boolean isTimeout(Throwable error) {
        Throwable cause = error;
        while (cause != null) {
            String message = cause.getMessage();
            if (cause instanceof HttpTimeoutException
                    || cause instanceof TimeoutException
                    || (message != null && message.toLowerCase().contains("timeout"))) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }

    private Map<String, Object> parseObject(String response, List<String> allowedFields) {
        try {
            var node = JsonUtil.readTree(response);
            Map<String, Object> result = JsonUtil.parseObject(node, new TypeReference<>() {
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
