package com.vijay.springai.config;

import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class ChatModelConfig {

    @Bean
    @Primary
    public ChatModel chatModel(
            @Value("${ai.provider:openai}") String provider,
            OpenAiChatModel openAiChatModel,
            AnthropicChatModel anthropicChatModel,
            OllamaChatModel ollamaChatModel
    ) {
        return switch (provider.toLowerCase()) {
            case "anthropic", "claude" -> anthropicChatModel;
            case "ollama", "local" -> ollamaChatModel;
            case "openai" -> openAiChatModel;
            default -> throw new IllegalArgumentException(
                    "Unsupported ai.provider='%s'. Use openai, anthropic, or ollama.".formatted(provider)
            );
        };
    }
}
