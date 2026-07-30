package com.example.worrydoll.domain.entity;

import lombok.Builder;

@Builder
public record ChatDialog(long userId, String type, String content) {
}
