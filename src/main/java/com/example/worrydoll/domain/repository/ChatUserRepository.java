package com.example.worrydoll.domain.repository;

import com.example.worrydoll.domain.entity.ChatUser;

import java.util.Optional;

public interface ChatUserRepository {
    ChatUser create(ChatUser chatUser);

    Optional<ChatUser> findByName(String name);
}
