package com.example.worrydoll.presenstation.dto;

import com.example.worrydoll.domain.entity.ChatUser;

public record ChatUserFormDTO(String userName) {
    public ChatUser toEntity() {
        return ChatUser.builder().name(userName).build();
    }
}
