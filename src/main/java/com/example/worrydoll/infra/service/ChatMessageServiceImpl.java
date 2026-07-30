package com.example.worrydoll.infra.service;

import com.example.worrydoll.application.service.ChatMessageService;
import com.example.worrydoll.domain.entity.ChatDialog;
import com.example.worrydoll.infra.repository.ChatMessageJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChatMessageServiceImpl implements ChatMessageService {
    private final ChatClient client;
    private final ChatMessageJpaRepository repository;
    private final VectorStore vectorStore;

    @Transactional
    @Override
    public void chat(ChatDialog dialog) {
        client.prompt()
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, dialog.userId()))
                .user(dialog.content())
                .call().content();
        vectorStore.add(List.of(Document.builder()
                .text(dialog.content())
                .metadata(Map.of("userId", dialog.userId()))
                .build()));
    }

    @Override
    public List<ChatDialog> findMessages(long id) {
        return repository.findAllByConversationId(Long.toString(id))
                .stream().map(m -> ChatDialog
                        .builder()
                        .userId(Long.parseLong(m.getConversationId()))
                        .type(m.getMessageType())
                        .content(m.getContent())
                        .build()).toList();
    }
}
