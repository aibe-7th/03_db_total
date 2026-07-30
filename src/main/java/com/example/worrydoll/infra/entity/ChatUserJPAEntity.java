package com.example.worrydoll.infra.entity;

import com.example.worrydoll.domain.entity.ChatUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "chat_user")
public class ChatUserJPAEntity extends BaseEntity {
    @Column(unique = true)
    private String name;

    public static ChatUserJPAEntity fromEntity(ChatUser chatUser) {
        return ChatUserJPAEntity.builder()
                .name(chatUser.name())
                .build();
    }

    public ChatUser toEntity() {
        return new ChatUser(getId(), name);
    }
}
