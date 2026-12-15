package com.th.erp.biz.ai.gateway;

import com.th.common.ai.config.props.AiProperties;
import com.th.common.core.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeTypeUtils;

import java.net.http.HttpTimeoutException;
import java.util.Locale;
import java.util.concurrent.TimeoutException;

/**
 * Spring AI 模型网关
 *
 * <p>模型连接统一使用 Spring AI 标准配置 {@code spring.ai.openai.*}；
 * 未启用、超时和输出不合法分别映射为 AI_001、AI_002 和 AI_003。
 *
 * <p>DeepSeek 不支持原生 {@code json_schema}，因此采用 {@code JSON_OBJECT} 输出、
 * 用户提示词附带 Schema、{@code validateSchema()} 本地校验与失败重试的组合策略。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AiGateway {
    private final ChatClient chatClient;
    private final AiProperties aiProperties;

    private static final int AI_DISABLED = 50301;
    private static final int AI_TIMEOUT = 50401;
    private static final int AI_INVALID_OUTPUT = 42201;

    public <T> T call(String userPrompt, Class<T> responseType) {
        return call(userPrompt, responseType, null, null, null);
    }

    /**
     * 调用模型并转换为指定类型的结构化结果。
     *
     * <p>要求 JSON → 本地按 Schema 校验 → 带错误反馈自动重试 → 仍失败则明确终止并走人工/公式兜底。
     */
    public <T> T call(String userPrompt, Class<T> responseType,
                      byte[] fileData, String contentType, String fileName) {
        requireEnabled();
        T result = execute(userPrompt, responseType, fileData, contentType, fileName);
        if (result == null) {
            throw invalidOutput("empty output");
        }
        return result;
    }

    private void requireEnabled() {
        if (!aiProperties.isEnable()) {
            throw new ServiceException(AI_DISABLED, "AI 功能未启用，请手工完成当前操作");
        }
    }

    private <T> T execute(String userPrompt, Class<T> responseType,
                          byte[] fileData, String contentType, String fileName) {
        try {
            var request = chatClient.prompt().system(aiProperties.getSystemPrompt());
            if (fileData == null || fileData.length == 0) {
                return request.user(userPrompt).call()
                        .entity(responseType, ChatClient.EntityParamSpec::validateSchema);
            }
            return request.messages(fileMessage(userPrompt, fileData, contentType, fileName))
                    .call().entity(responseType, ChatClient.EntityParamSpec::validateSchema);
        } catch (Exception e) {
            throw translateFailure(e);
        }
    }

    private UserMessage fileMessage(String text, byte[] fileData, String contentType, String fileName) {
        Media media = new Media(MimeTypeUtils.parseMimeType(contentType),
                new ByteArrayResource(fileData) {
                    @Override
                    public String getFilename() {
                        return fileName;
                    }
                });
        return UserMessage.builder().text(text).media(media).build();
    }

    private ServiceException translateFailure(Exception error) {
        if (isTimeout(error)) {
            return new ServiceException(AI_TIMEOUT, "AI 调用超时，请手工完成当前操作");
        }
        log.warn("Spring AI 调用失败", error);
        return new ServiceException(AI_INVALID_OUTPUT, "AI 输出格式不合法或服务响应异常，请手工完成当前操作");
    }

    private ServiceException invalidOutput(String reason) {
        log.warn("AI gateway output rejected: {}", reason);
        return new ServiceException(AI_INVALID_OUTPUT, "AI 输出格式不合法，请手工完成当前操作");
    }

    private boolean isTimeout(Throwable error) {
        Throwable cause = error;
        while (cause != null) {
            String message = cause.getMessage();
            if (cause instanceof HttpTimeoutException
                    || cause instanceof TimeoutException
                    || (message != null && message.toLowerCase(Locale.ROOT).contains("timeout"))) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }

}
