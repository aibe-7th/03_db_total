package com.example.worrydoll.application.service;

import com.example.worrydoll.domain.entity.ChatDialog;

import java.util.List;

public interface ChatMessageService {
    String chat(ChatDialog dialog);

    List<ChatDialog> findMessages(long id);
}
