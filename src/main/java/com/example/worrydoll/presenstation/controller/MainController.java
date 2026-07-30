package com.example.worrydoll.presenstation.controller;

import com.example.worrydoll.application.service.ChatMessageService;
import com.example.worrydoll.presenstation.dto.ChatUserViewDTO;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping
@RequiredArgsConstructor
public class MainController {
    private final ChatMessageService service;

    @GetMapping
    public String index(HttpSession session, Model model) {
        ChatUserViewDTO dto = (ChatUserViewDTO) session.getAttribute("user");
        if (dto != null) {
            model.addAttribute("messages", service.findMessages(dto.getId()));
        }
        return "index";
    }
}
