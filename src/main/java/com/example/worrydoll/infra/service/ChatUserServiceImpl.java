package com.example.worrydoll.infra.service;

import com.example.worrydoll.application.service.ChatUserService;
import com.example.worrydoll.domain.entity.ChatUser;
import com.example.worrydoll.domain.repository.ChatUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChatUserServiceImpl implements ChatUserService {
    private final ChatUserRepository repository;

    @Transactional
    @Override
    public ChatUser save(ChatUser chatUser) {
        return repository.create(chatUser);
    }

    @Override
    public ChatUser findByName(String name) {
        return repository.findByName(name).orElseThrow();
    }

    @Transactional
    @Override
    public ChatUser upsert(ChatUser chatUser) {
        try {
            return findByName(chatUser.name());
        } catch (NoSuchElementException e) {
            return save(chatUser);
        }
    }


}
