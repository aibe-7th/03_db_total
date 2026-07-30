package com.example.worrydoll.infra.repository;

import com.example.worrydoll.infra.entity.ChatUserJPAEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChatUserJpaRepository extends JpaRepository<ChatUserJPAEntity, Long> {
    Optional<ChatUserJPAEntity> findByName(String name);
}
