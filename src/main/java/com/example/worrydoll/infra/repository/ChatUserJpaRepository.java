package com.example.worrydoll.infra.repository;

import com.example.worrydoll.infra.entity.ChatUserJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChatUserJpaRepository extends JpaRepository<ChatUserJpaEntity, Long> {
    Optional<ChatUserJpaEntity> findByName(String name);
}
