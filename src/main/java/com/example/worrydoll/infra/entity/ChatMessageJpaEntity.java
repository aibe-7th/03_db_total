package com.example.worrydoll.infra.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.ai.chat.messages.*;

@Table(name = "chat_message")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class ChatMessageJpaEntity extends BaseJpaEntity {
    private String conversationId;
    private String messageType;
    private String content;
    private int seq;
    @ManyToOne
    @JoinColumn(name = "chat_user_id")
    private ChatUserJpaEntity chatUser;

    public Message toMessage() {
        MessageType messageType = MessageType.valueOf(this.messageType);
        return switch (messageType) {
            case USER -> new UserMessage(this.content);
            case ASSISTANT -> new AssistantMessage(this.content); // AI의 메시지
            case SYSTEM -> new SystemMessage(this.content);
            default -> throw new IllegalArgumentException("지원하지 않는 메시지 타입: %s".formatted(messageType));
        };
    }

    public static ChatMessageJpaEntity fromMessage(Message message, String conversationId, int seq, ChatUserJpaEntity user) {
        return ChatMessageJpaEntity.builder()
                .conversationId(conversationId)
                .messageType(message.getMessageType().name())
                .content(message.getText())
                .seq(seq)
                .chatUser(user)
                .build();
    }
}


