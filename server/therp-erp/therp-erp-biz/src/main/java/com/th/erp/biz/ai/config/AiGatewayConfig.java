package com.th.erp.biz.ai.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * AI 模型 HTTP 客户端配置
 */
@Configuration
public class AiGatewayConfig {

    @Bean
    RestClient aiRestClient(RestClient.Builder builder) {
        return builder.requestFactory(new JdkClientHttpRequestFactory()).build();
    }
}
