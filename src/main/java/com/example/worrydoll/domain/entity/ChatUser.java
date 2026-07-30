package com.example.worrydoll.domain.entity;

import lombok.Builder;

@Builder
public record ChatUser(long id, String name) {
}
