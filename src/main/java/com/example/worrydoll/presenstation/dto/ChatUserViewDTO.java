package com.example.worrydoll.presenstation.dto;

import com.example.worrydoll.domain.entity.ChatUser;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class ChatUserViewDTO {
    private long id;
    private String name;

    public static ChatUserViewDTO fromEntity(ChatUser user) {
        return ChatUserViewDTO.builder()
                .id(user.id())
                .name(user.name())
                .build();
    }
}
