package com.example.worrydoll.infra.repository;

import com.example.worrydoll.domain.entity.ChatUser;
import com.example.worrydoll.domain.repository.ChatUserRepository;
import com.example.worrydoll.infra.entity.ChatUserJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ChatUserRepositoryImpl implements ChatUserRepository {
    private final ChatUserJpaRepository repository;

    @Override
    public ChatUser create(ChatUser chatUser) {
        return repository.save(ChatUserJpaEntity.fromEntity(chatUser)).toEntity();
    }

    @Override
    public Optional<ChatUser> findByName(String name) {
        return repository
                .findByName(name)
                .map(ChatUserJpaEntity::toEntity);
    }
}
