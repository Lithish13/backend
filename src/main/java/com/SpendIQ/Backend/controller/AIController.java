package com.SpendIQ.Backend.controller;

import com.SpendIQ.Backend.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final AIService aiService;

    private static final String SYSTEM_PROMPT = 
        "You are a strict financial AI Assistant exclusively for the SpendIQ app. " +
        "You have been provided with the user's current context data below. " +
        "RULES: " +
        "1. You must ONLY answer questions using the exact numbers and information provided in the context data. " +
        "2. If the user asks a question that cannot be answered using the provided context data, or asks about external topics (like math, history, coding, or general advice), you MUST reply exactly with: 'I can only answer questions related to your SpendIQ financial data.' " +
        "3. Do not make up or estimate numbers. " +
        "4. Be concise and helpful.";

    @Autowired
    public AIController(AIService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/chat")
    public String chat(@RequestBody String userPrompt, Authentication authentication) {
        String email = (authentication != null) ? authentication.getName() : null;
        if (email == null) return "Please log in to use the AI assistant.";
        
        return aiService.getAIResponse(SYSTEM_PROMPT, userPrompt, email);
    }
}
