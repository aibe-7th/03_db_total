package com.example.worrydoll.application.service;

import com.example.worrydoll.domain.entity.ChatUser;

public interface ChatUserService {
    ChatUser save(ChatUser chatUser);

    ChatUser findByName(String name);

    ChatUser upsert(ChatUser chatUser);
}
