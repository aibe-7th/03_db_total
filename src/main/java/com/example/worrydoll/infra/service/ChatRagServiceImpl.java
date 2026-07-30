package com.example.worrydoll.infra.service;

import com.example.worrydoll.application.service.ChatRagService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatRagServiceImpl implements ChatRagService {
    private final VectorStore vectorStore;
    @Qualifier("ragChatClient")
    private final ChatClient ragChatClient;

    @Override
    public String search(String query, long userId) {
        String systemPrompt = """
                컨텍스트는 이 사용자가 과거에 걱정인형에게 털어놓은 걱정 기록이야.
                사용자의 질문과 비슷한 걱정이 기록에 있으면, 어떤 걱정을 했었는지 짧게 요약해서 친절한 한글로 알려줘.
                비슷한 기록이 하나도 없을 때만 '비슷한 걱정을 찾을 수 없어요'라고 답해.
                기록에 없는 내용은 지어내지 마.
                """;
        return ragChatClient.prompt()
                .system(systemPrompt)
                .user(query)
                .advisors(a -> a.param(
                        QuestionAnswerAdvisor.FILTER_EXPRESSION,
                        // 메타데이터에 숫자로 저장되므로 따옴표를 붙이면 매칭되지 않는다
                        "userId == %s".formatted(userId)))
                .advisors(
                        QuestionAnswerAdvisor.builder(vectorStore)
                                .searchRequest(SearchRequest
                                        .builder()
//                                        .topK(4) // default
                                        // bge-m3 기준 관련 질의 0.6대, 무관 질의 0.45 근처로 측정되어 그 사이 값
                                        .similarityThreshold(0.55)
                                        .build()).build()
                )
                .call().content();

    }
}
