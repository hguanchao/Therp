package com.th.erp.biz.ai.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

/**
 * AI 模型 HTTP 客户端配置
 */
@Configuration
public class AiGatewayConfig {

    @Value("${therp.ai.connect-timeout-ms:5000}")
    private long connectTimeoutMs;

    @Bean
    RestClient aiRestClient(RestClient.Builder builder) {
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofMillis(connectTimeoutMs)).build());
        return builder.requestFactory(factory).build();
    }
}
