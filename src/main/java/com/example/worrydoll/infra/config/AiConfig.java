package com.example.worrydoll.infra.config;

import com.example.worrydoll.infra.property.CloudflareProperties;
import com.example.worrydoll.infra.property.GroqProperties;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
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

    @Bean
    public ChatModel groqChatModel(GroqProperties groq) {
        return OpenAiChatModel.builder()
                .options(OpenAiChatOptions.builder()
                        .baseUrl(groq.baseUrl())
                        .apiKey(groq.apiKey())
                        .build())
                .build();
    }
}
