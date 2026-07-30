package com.example.worrydoll.infra.config;

import com.example.worrydoll.infra.property.CloudflareProperties;
import com.example.worrydoll.infra.property.GroqProperties;
import okhttp3.Interceptor;
import okhttp3.Response;
import okhttp3.ResponseBody;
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

import java.util.Objects;

@Configuration
public class AiConfig {
    @Bean
    public EmbeddingModel bgeEmbeddingModel(CloudflareProperties cf) {
        return OpenAiEmbeddingModel.builder()
                .options(OpenAiEmbeddingOptions.builder()
                        .baseUrl(cf.baseUrl())
                        .apiKey(cf.apiKey())
                        .model("@cf/baai/bge-m3")
                        .build())
                // Cloudflare 응답에 usage 가 없어 SDK 가 실패 -> 주입
                .httpClientBuilderCustomizer(b -> b.interceptor(usageInjector()))
                .build();
    }

    /**
     * Cloudflare 의 OpenAI 호환 임베딩 응답에는 필수 필드인 usage 가 빠져 있어
     * openai-java 가 {@code `usage` is not set} 으로 실패한다. 응답 맨 앞에 채워 넣는다.
     */
    private Interceptor usageInjector() {
        return chain -> {
            try (Response response = chain.proceed(chain.request())) {
                ResponseBody body = response.body();
                String json = Objects.requireNonNull(body).string()
                        .replaceFirst("\\{", "{\"usage\":{\"prompt_tokens\":0,\"total_tokens\":0},");
                return response.newBuilder()
                        .body(ResponseBody.create(json, body.contentType()))
                        .build();
            }
        };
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

    @Primary
    @Bean
    public ChatClient groqChatClient(ChatModel chatModel, ChatMemory chatMemory) {
        String systemPrompt = "너는 걱정을 대신 해주는 걱정인형이야. 사용자에게 친절하고 자상한 한글 메시지로 간결하게 대답하도록 해.";
        return ChatClient.builder(chatModel)
                .defaultSystem(systemPrompt)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    /**
     * RAG 검색 전용 클라이언트.
     * 검색 질문/답변까지 대화 메모리에 쌓이면 걱정인형 대화 기록에 섞이므로 메모리 어드바이저를 붙이지 않는다.
     */
    @Bean
    public ChatClient ragChatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }
}
