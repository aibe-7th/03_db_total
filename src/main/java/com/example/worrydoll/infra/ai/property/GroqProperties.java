package com.example.worrydoll.infra.ai.property;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("spring.ai.groq")
public record GroqProperties(
        String apiKey,
        String baseUrl) {
}
