package com.example.worrydoll.infra.ai.property;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("spring.ai.cloudflare")
public record CloudflareProperties(
        String apiKey,
        String baseUrl) {
}
