package com.example.worrydoll.infra.config;

import com.example.worrydoll.infra.property.CloudflareProperties;
import com.example.worrydoll.infra.property.GroqProperties;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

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

    @Primary
    @Bean
    public ChatModel groqChatModel(GroqProperties groq) {
        return OpenAiChatModel.builder()
                .options(OpenAiChatOptions.builder()
                        .baseUrl(groq.baseUrl())
                        .apiKey(groq.apiKey())
                        .model("openai/gpt-oss-120b")
                        .build())
                .build();
    }

    @Primary
    @Bean
    public ChatMemory messageWindow(ChatMemoryRepository chatMemoryRepository) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(chatMemoryRepository)
                // .maxMessages(20) // default
                .build();
    }

    @Bean
    public ChatClient groqChatClient(ChatModel chatModel, ChatMemory chatMemory) {
        String systemPrompt = "너는 걱정을 대신 해주는 걱정인형이야. 사용자에게 친절하고 자상한 한글 메시지로 간결하게 대답하도록 해.";
        return ChatClient.builder(chatModel)
                .defaultSystem(systemPrompt)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }
}
