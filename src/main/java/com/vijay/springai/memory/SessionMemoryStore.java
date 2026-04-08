package com.vijay.springai.memory;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SessionMemoryStore implements ChatMemory {

    private final Map<String, List<Message>> memory = new ConcurrentHashMap<>();

    @Override
    public void add(String conversationId, List<Message> messages) {
        memory.compute(conversationId, (key, existing) -> {
            if (existing == null) {
                return new java.util.ArrayList<>(messages);
            }
            existing.addAll(messages);
            return existing;
        });
    }

    @Override
    public List<Message> get(String conversationId) {
        return memory.getOrDefault(conversationId, List.of());
    }

    @Override
    public void clear(String conversationId) {
        memory.remove(conversationId);
    }
}
