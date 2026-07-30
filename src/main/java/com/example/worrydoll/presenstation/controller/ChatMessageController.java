package com.example.worrydoll.presenstation.controller;

import com.example.worrydoll.application.service.ChatMessageService;
import com.example.worrydoll.application.service.ChatRagService;
import com.example.worrydoll.domain.entity.ChatDialog;
import com.example.worrydoll.presenstation.dto.ChatUserViewDTO;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatMessageController {
    private final ChatMessageService service;
    private final ChatRagService ragService;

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

    @PostMapping("/search")
    public String search(@RequestParam String query, HttpSession session, RedirectAttributes redirectAttributes) {
        ChatUserViewDTO dto = (ChatUserViewDTO) session.getAttribute("user");
        String result = ragService.search(query, dto.getId());
        redirectAttributes.addFlashAttribute("search", result);
        return "redirect:/";
    }
}
