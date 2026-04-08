package com.vijay.springai.controller;

import com.vijay.springai.model.AnalysisResult;
import com.vijay.springai.model.ChatRequest;
import com.vijay.springai.model.ChatResponse;
import com.vijay.springai.service.ChatService;
import com.vijay.springai.service.ConversationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatService chatService;
    private final ConversationService conversationService;

    public ChatController(ChatService chatService, ConversationService conversationService) {
        this.chatService = chatService;
        this.conversationService = conversationService;
    }

    @PostMapping("/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return new ChatResponse(chatService.simpleChat(request.message()));
    }

    @PostMapping("/chat/conversation")
    public ChatResponse conversation(@Valid @RequestBody ChatRequest request) {
        String sessionId = request.sessionId() == null || request.sessionId().isBlank()
                ? "default-session"
                : request.sessionId();

        return new ChatResponse(conversationService.chatWithMemory(sessionId, request.message()));
    }

    @PostMapping("/chat/structured")
    public AnalysisResult structured(@Valid @RequestBody ChatRequest request) {
        return chatService.analyzeStructured(request.message());
    }

    @DeleteMapping("/session/{id}")
    public ResponseEntity<Void> clearSession(@PathVariable("id") String sessionId) {
        conversationService.clearSession(sessionId);
        return ResponseEntity.noContent().build();
    }
}
