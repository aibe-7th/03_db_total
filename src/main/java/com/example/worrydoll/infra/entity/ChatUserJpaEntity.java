package com.example.worrydoll.infra.entity;

import com.example.worrydoll.domain.entity.ChatUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "chat_user")
public class ChatUserJpaEntity extends BaseJpaEntity {
    @Column(unique = true)
    private String name;
    @OneToMany(mappedBy = "chatUser")
    private List<ChatMessageJpaEntity> messages = new ArrayList<>();

    public static ChatUserJpaEntity fromEntity(ChatUser chatUser) {
        return ChatUserJpaEntity.builder()
                .name(chatUser.name())
                .build();
    }

    public ChatUser toEntity() {
        return new ChatUser(getId(), name);
    }
}
