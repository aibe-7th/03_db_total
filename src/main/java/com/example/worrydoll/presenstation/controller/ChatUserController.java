package com.example.worrydoll.presenstation.controller;

import com.example.worrydoll.application.service.ChatUserService;
import com.example.worrydoll.presenstation.dto.ChatUserFormDTO;
import com.example.worrydoll.presenstation.dto.ChatUserViewDTO;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
public class ChatUserController {
    private final ChatUserService service;

    @PostMapping
    public String upsert(@ModelAttribute ChatUserFormDTO dto, HttpSession session) {
        session.setAttribute("user",
                ChatUserViewDTO.fromEntity(
                        service.upsert(dto.toEntity())));
        return "redirect:/";
    }
}
