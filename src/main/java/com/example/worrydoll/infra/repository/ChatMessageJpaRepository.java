package com.example.worrydoll.infra.repository;

import com.example.worrydoll.infra.entity.ChatMessageJpaEntity;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ChatMessageJpaRepository extends JpaRepository<ChatMessageJpaEntity, Long> {
    @Query("SELECT DISTINCT cm.conversationId FROM ChatMessageJpaEntity cm")
    List<String> findConversationIds();

    @NonNull List<ChatMessageJpaEntity> findAllByConversationId(@NonNull String conversationId);

    void deleteAllByConversationId(@NonNull String conversationId);
}
