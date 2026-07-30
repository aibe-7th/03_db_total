package com.example.worrydoll.infra.service;

import com.example.worrydoll.application.service.ChatMessageService;
import com.example.worrydoll.domain.entity.ChatDialog;
import com.example.worrydoll.infra.repository.ChatMessageJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChatMessageServiceImpl implements ChatMessageService {
    private final ChatClient client;
    private final ChatMessageJpaRepository repository;

    @Transactional
    @Override
    public String chat(ChatDialog dialog) {
        return client.prompt()
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, dialog.userId()))
                .user(dialog.content())
                .call().content();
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
