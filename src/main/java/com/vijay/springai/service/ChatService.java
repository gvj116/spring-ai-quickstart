package com.vijay.springai.service;

import com.vijay.springai.config.AiConfig.AiProperties;
import com.vijay.springai.model.AnalysisResult;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.regex.Pattern;

@Service
public class ChatService {

    private static final Pattern THINK_BLOCK_PATTERN = Pattern.compile("(?is)<think>.*?</think>");
    private final ChatClient chatClient;

    public ChatService(ChatClient.Builder builder, AiProperties aiProperties) {
        this.chatClient = builder
                .defaultSystem(aiProperties.systemPrompt() + "\nDo not include <think> tags or private reasoning in responses.")
                .build();
    }

    public String simpleChat(String message) {
        String reply = chatClient.prompt()
                .advisors(a -> a.param("chat_memory_conversation_id", "single-turn"))
                .user(message)
                .call()
                .content();
        return sanitizeThinking(reply);
    }

    public Flux<String> streamChat(String message) {
        return chatClient.prompt()
                .user(message)
                .stream()
                .content()
                .map(this::sanitizeThinking);
    }

    public AnalysisResult analyzeStructured(String textToAnalyze) {
        BeanOutputConverter<AnalysisResult> converter = new BeanOutputConverter<>(AnalysisResult.class);
        String prompt = """
                Analyze the following text and provide a JSON response.
                Text: %s

                %s
                """.formatted(textToAnalyze, converter.getFormat());

        String rawResponse = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        return converter.convert(sanitizeThinking(rawResponse));
    }

    private String sanitizeThinking(String text) {
        if (text == null || text.isBlank()) {
            return text;
        }
        return THINK_BLOCK_PATTERN.matcher(text).replaceAll("").trim();
    }
}
