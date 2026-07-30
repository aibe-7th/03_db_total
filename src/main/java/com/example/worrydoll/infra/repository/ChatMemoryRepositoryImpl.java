package com.example.worrydoll.infra.repository;

import com.example.worrydoll.infra.entity.ChatMessageJpaEntity;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class ChatMemoryRepositoryImpl implements ChatMemoryRepository {
    private final ChatMessageJpaRepository repository;
    private final ChatUserJpaRepository userRepository;

    @Override
    public @NonNull List<String> findConversationIds() {
        return repository.findConversationIds();
    }

    @Override
    public @NonNull List<Message> findByConversationId(@NonNull String conversationId) {
        return repository.findAllByConversationId(conversationId).stream().map(ChatMessageJpaEntity::toMessage).toList();
    }

    @Transactional
    @Override
    public void saveAll(@NonNull String conversationId, @NonNull List<Message> messages) {
        repository.deleteAllByConversationId(conversationId);
        List<ChatMessageJpaEntity> chatMessages = new ArrayList<>();
        for (Message m : messages) {
            chatMessages.add(ChatMessageJpaEntity.fromMessage(m, conversationId, chatMessages.size(),
                    userRepository.findById(Long.parseLong(conversationId)).orElseThrow()));
        }
        repository.saveAll(chatMessages);
    }

    @Transactional
    @Override
    public void deleteByConversationId(@NonNull String conversationId) {
        repository.deleteAllByConversationId(conversationId);
    }
}
