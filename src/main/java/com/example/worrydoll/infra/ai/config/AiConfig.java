package com.example.worrydoll.infra.ai.config;

import com.example.worrydoll.infra.ai.property.CloudflareProperties;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {
    @Bean
    public EmbeddingModel bgeEmbeddingModel(CloudflareProperties cf) {
        return OpenAiEmbeddingModel.builder()
                .options(OpenAiEmbeddingOptions.builder()
                        .baseUrl(cf.baseUrl())
                        .apiKey(cf.apiKey())
                        .build())
                .build();
    }
}
