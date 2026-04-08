package com.vijay.springai.service;

import com.vijay.springai.config.AiConfig.AiProperties;
import com.vijay.springai.memory.SessionMemoryStore;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
public class ConversationService {

    private static final Pattern THINK_BLOCK_PATTERN = Pattern.compile("(?is)<think>.*?</think>");
    private final ChatClient chatClient;
    private final SessionMemoryStore sessionMemoryStore;

    public ConversationService(ChatClient.Builder builder, SessionMemoryStore sessionMemoryStore, AiProperties aiProperties) {
        this.sessionMemoryStore = sessionMemoryStore;
        this.chatClient = builder
                .defaultSystem(aiProperties.systemPrompt() + "\nDo not include <think> tags or private reasoning in responses.")
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(sessionMemoryStore).build())
                .build();
    }

    public String chatWithMemory(String sessionId, String message) {
        String reply = chatClient.prompt()
                .user(message)
                .advisors(a -> a.param("chat_memory_conversation_id", sessionId))
                .call()
                .content();
        return sanitizeThinking(reply);
    }

    public void clearSession(String sessionId) {
        sessionMemoryStore.clear(sessionId);
    }

    private String sanitizeThinking(String text) {
        if (text == null || text.isBlank()) {
            return text;
        }
        return THINK_BLOCK_PATTERN.matcher(text).replaceAll("").trim();
    }
}
