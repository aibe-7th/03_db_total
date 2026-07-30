package com.example.worrydoll.presenstation.controller;

import com.example.worrydoll.application.service.ChatMessageService;
import com.example.worrydoll.domain.entity.ChatDialog;
import com.example.worrydoll.presenstation.dto.ChatUserViewDTO;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatMessageController {
    private final ChatMessageService service;

    @PostMapping
    public String chat(@RequestParam String chatMessage, HttpSession session) {
        ChatUserViewDTO dto = (ChatUserViewDTO) session.getAttribute("user");
        service.chat(
                ChatDialog.builder()
                        .userId(dto.getId())
                        .content(chatMessage)
                        .build());
        return "redirect:/";
    }
}
